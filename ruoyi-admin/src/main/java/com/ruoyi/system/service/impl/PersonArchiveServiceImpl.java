package com.ruoyi.system.service.impl;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.PageUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.mapper.*;
import com.ruoyi.system.parser.PersonArchiveParser;
import com.ruoyi.system.service.IPersonArchiveService;
import com.ruoyi.system.service.ImportProgressService;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.utils.poi.ExcelUtil;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PersonArchiveServiceImpl implements IPersonArchiveService {

    @Autowired
    private PersonArchiveMapper personMapper;
    @Autowired
    private  PersonPhonesMapper phoneMapper;
    @Autowired
    private  DriverArchiveMapper driverMapper;
    @Autowired
    private  VehicleArchiveMapper vehicleMapper;
    @Autowired
    private  PassportInfoMapper passportMapper;
    @Autowired
    private  MarriageInfoMapper marriageMapper;
    @Autowired
    private  CompanyInfoMapper companyMapper;
    @Autowired
    private  EducationInfoMapper educationMapper;
    @Autowired
    private  VehicleViolationMapper violationMapper;
    @Autowired
    private  TravelTrajectoryMapper trajectoryMapper;
    @Autowired
    private EntryExitRecordMapper entryExitMapper;
    @Autowired
    private AirlineDepartureMapper airlineMapper;
    @Autowired
    private AccommodationRecordMapper accommodationMapper;
    @Autowired
    private ImportProgressService importProgressService;

    private final Map<String, ImportProgressService.ImportProgress> progressMap = new ConcurrentHashMap<>();
    @Override
    public List<PersonArchive> selectPersonArchiveList(PersonArchive personArchive) {
        return personMapper.selectPersonArchiveList(personArchive);
    }



    @Override
    public PersonArchive selectPersonArchiveById(Long id) {
        return personMapper.selectPersonArchiveById(id);
    }

    @Override
    public PersonArchive selectPersonArchiveByIdCard(String idCard) {
        return personMapper.selectPersonArchiveByIdCard(idCard);
    }

    @Override
    public int insertPersonArchive(PersonArchive personArchive) {
        return personMapper.insertPersonArchive(personArchive);
    }

    @Override
    public int updatePersonArchive(PersonArchive personArchive) {
        return personMapper.updatePersonArchive(personArchive);
    }

    @Override
    public int deletePersonArchiveByIds(Long[] ids) {
        return personMapper.deletePersonArchiveByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importPersonArchive(MultipartFile file,Long caseId,String sessionId) throws Exception {
        importProgressService.startProgress(sessionId, 0);
        importProgressService.updateProgress(sessionId, 0, "开始导入人员档案", 0, 0);
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            // 1. 处理人员档案Sheet
            Sheet personSheet = workbook.getSheetAt(0);
            if (personSheet == null) {
                throw new Exception("Excel中缺少人员档案Sheet");
            }

            // 修复：跳过照片单元格，从正确位置读取人员档案文本
            String personText = extractPersonTextFromSheet(personSheet);
            if (StringUtils.isEmpty(personText)) {
                throw new Exception("人员档案内容为空，请检查Excel文件格式");
            }
// 调试：打印提取的文本
            System.out.println("===== 提取的人员档案文本开始 =====");
            System.out.println(personText);
            System.out.println("===== 提取的人员档案文本结束 =====");
            // 更新进度
            importProgressService.updateProgress(sessionId, 10, "解析人员档案信息", 0, 0);
            // 解析人员档案
            PersonArchive person = PersonArchiveParser.parse(personText);
            if (person == null || StringUtils.isEmpty(person.getIdCard())) {
                throw new Exception("人员档案解析失败或身份证号为空");
            }
            // 关键修复：验证必要字段
            if (StringUtils.isEmpty(person.getName())) {
                throw new Exception("人员档案解析失败：姓名为空");
            }
            if (StringUtils.isEmpty(person.getIdCard())) {
                throw new Exception("人员档案解析失败：身份证号为空");
            }

            System.out.println("解析后的人员信息:");
            System.out.println("姓名: " + person.getName());
            System.out.println("身份证: " + person.getIdCard());
            System.out.println("性别: " + person.getGender());
            importProgressService.updateProgress(sessionId, 20, "保存人员信息", 0, 0);
            // 保存人员信息
            PersonArchive existPerson = personMapper.selectPersonArchiveByIdCard(person.getIdCard());
            if (existPerson != null) {
                person.setId(existPerson.getId());
                personMapper.updatePersonArchive(person);
                deleteRelatedPersonData(existPerson.getId());
            } else {
                person.setCaseId(caseId);
                personMapper.insertPersonArchive(person);
            }

            Long personId = person.getId();
// 更新进度
            importProgressService.updateProgress(sessionId, 30, "人员信息保存完成", 1, 1);

            // 2. 处理其他标准Sheet
            importProgressService.updateProgress(sessionId, 40, "开始处理其他信息", 1, 1);
            // 2. 处理其他标准Sheet
            processStandardSheets(workbook, personId,sessionId);
            // 标记完成
            importProgressService.completeProgress(sessionId, "人员档案导入完成", 1, 1);

        } catch (Exception e) {
            // 标记失败
            importProgressService.failProgress(sessionId, "导入失败: " + e.getMessage());
            throw new Exception("导入失败: " + e.getMessage(), e);
        }
    }
    /**
     * 从Excel中提取照片
     */
    private void extractPhotoFromExcel(Sheet sheet, PersonArchive person) {
        try {
            // 获取第一行第一列的照片（根据您之前的描述）
            Row firstRow = sheet.getRow(0);
            if (firstRow != null) {
                Cell photoCell = firstRow.getCell(0);

                // 检查单元格是否包含图片
                if (photoCell != null) {
                    // 尝试获取图片数据
                    byte[] imageData = extractImageFromCell(photoCell);
                    if (imageData != null && imageData.length > 0) {
                        // 保存照片到文件系统
                        String photoPath = savePhotoToFileSystem(person.getIdCard(), imageData);
                        //person.setPhotoPath(photoPath);
                        System.out.println("成功提取并保存人员照片");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("提取照片失败: " + e.getMessage());
        }
    }

    /**
     * 从单元格提取图片数据
     */
    private byte[] extractImageFromCell(Cell cell) {
        // 这里需要根据POI的API来提取嵌入式图片
        // 具体实现取决于Excel中图片的存储方式
        return null; // 需要具体实现
    }

    /**
     * 保存照片到文件系统
     */
    private String savePhotoToFileSystem(String idCard, byte[] imageData) {
        try {
            // 创建照片存储目录
            String basePath = "/uploads/person-photos/";
            File directory = new File(basePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 生成文件名：身份证号 + 时间戳
            String fileName = idCard + "_" + System.currentTimeMillis() + ".jpg";
            String filePath = basePath + fileName;

            // 写入文件
            Files.write(Paths.get(filePath), imageData);

            return filePath;
        } catch (Exception e) {
            System.err.println("保存照片文件失败: " + e.getMessage());
            return null;
        }
    }
    /**
     * 删除人员所有相关子表数据
     */
    private void deleteRelatedPersonData(Long personId) {
        try {
            System.out.println("删除人员相关子表数据，人员ID: " + personId);

            // 删除电话号码
            phoneMapper.deleteByPersonId(personId);
            System.out.println("删除电话号码记录");

            // 删除驾驶人信息
            driverMapper.deleteByPersonId(personId);
            System.out.println("删除驾驶人记录");

            // 删除机动车信息
            vehicleMapper.deleteByPersonId(personId);
            System.out.println("删除机动车记录");

            // 删除出入境证件
            passportMapper.deleteByPersonId(personId);
            System.out.println("删除出入境证件记录");

            // 删除婚姻信息
            marriageMapper.deleteByPersonId(personId);
            System.out.println("删除婚姻信息记录");

            // 删除机构法人信息
            companyMapper.deleteByPersonId(personId);
            System.out.println("删除机构法人信息记录");

            // 删除学历信息
            educationMapper.deleteByPersonId(personId);
            System.out.println("删除学历信息记录");

            // 删除违章记录
            violationMapper.deleteByPersonId(personId);
            System.out.println("删除违章记录");

            // 删除轨迹记录
            trajectoryMapper.deleteByPersonId(personId);
            System.out.println("删除轨迹记录");

            // 删除出入境记录
            entryExitMapper.deleteByPersonId(personId);
            System.out.println("删除出入境记录");

            // 删除民航离港记录
            airlineMapper.deleteByPersonId(personId);
            System.out.println("删除民航离港记录");

            // 删除住宿记录
            accommodationMapper.deleteByPersonId(personId);
            System.out.println("删除住宿记录");

            System.out.println("所有相关子表数据已删除");
        } catch (Exception e) {
            System.err.println("删除相关数据失败: " + e.getMessage());
            throw new RuntimeException("删除相关数据失败", e);
        }
    }

    /**
     * 从Sheet中提取人员档案文本（修复照片单元格问题）
     */
    private String extractPersonTextFromSheet(Sheet sheet) {
        StringBuilder personText = new StringBuilder();

        try {
            // 方法1：从第二行开始读取（跳过照片行）
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // 读取该行的所有文本内容
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    String cellValue = getCellString(row, j);
                    if (StringUtils.isNotEmpty(cellValue)) {
                        personText.append(cellValue).append(" ");
                    }
                }
            }

            // 如果方法1没有找到数据，尝试方法2：查找特定的关键词
            if (personText.length() == 0) {
                personText = extractByKeywords(sheet);
            }

            return personText.toString().trim();

        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 通过关键词定位人员档案文本
     */
    private StringBuilder extractByKeywords(Sheet sheet) {
        StringBuilder text = new StringBuilder();

        // 常见的人员档案关键词
        String[] keywords = {"姓名", "身份证", "性别", "民族", "出生日期", "籍贯", "住址"};

        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            for (int j = 0; j < row.getLastCellNum(); j++) {
                String cellValue = getCellString(row, j);
                if (StringUtils.isNotEmpty(cellValue)) {
                    // 检查是否包含关键词
                    for (String keyword : keywords) {
                        if (cellValue.contains(keyword)) {
                            text.append(cellValue).append(" ");
                            break;
                        }
                    }
                }
            }
        }

        return text;
    }

    /**
     * 改进的单元格读取方法（处理图片单元格）
     */
    private String getCellString(Row row, int cellIndex) {
        if (row == null) return "";

        try {
            Cell cell = row.getCell(cellIndex);
            if (cell == null) return "";

            // 检查单元格类型，如果是图片或其他非文本类型，返回空字符串
            if (cell.getCellType() == CellType.BLANK ||
                    isPictureCell(cell)) {
                return "";
            }

            // 正常处理文本内容
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return new SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
                    } else {
                        double num = cell.getNumericCellValue();
                        if (num == (long) num) {
                            return String.valueOf((long) num);
                        } else {
                            return String.valueOf(num);
                        }
                    }
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    try {
                        return cell.getStringCellValue();
                    } catch (Exception e) {
                        return cell.getCellFormula();
                    }
                default:
                    return "";
            }
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 检查是否为图片单元格（简化版本）
     */
    private boolean isPictureCell(Cell cell) {
        // 在实际应用中，可能需要更复杂的逻辑来检测图片单元格
        // 这里使用简化逻辑：如果单元格有内容但无法获取文本，可能是图片
        try {
            cell.getStringCellValue();
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    private void processStandardSheets(Workbook workbook, Long personId,String sessionId) {
        System.out.println("===== 开始处理其他标准Sheet =====");
        System.out.println("工作簿中的Sheet数量: " + workbook.getNumberOfSheets());
        int totalSheets = workbook.getNumberOfSheets();
        int processedSheets = 0;
        // 打印所有Sheet名称
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            String sheetName = workbook.getSheetName(i);
            System.out.println("Sheet " + i + ": " + sheetName);
            int percent = 40 + (int)(60.0 * processedSheets / totalSheets);
            importProgressService.updateProgress(sessionId, percent,
                    "正在处理: " + sheetName, processedSheets, totalSheets);
            try {
                // 处理Sheet
                switch (sheetName) {
                    case "档案_全国驾驶人":
                        processDriverSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_全国机动车":
                        processVehicleSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_出入境证件":
                        processPassportSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_婚姻信息":
                        processMarriageSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_机构法人信息":
                        processCompanySheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_最高学历学位":
                        processEducationSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_机动车违章":
                        processViolationSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_全部轨迹":
                        processTrajectorySheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_出入境记录":
                        processEntryExitSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_民航离港记录":
                        processAirlineSheet(workbook.getSheet(sheetName), personId);
                        break;
                    case "档案_旅客住宿信息":
                        processAccommodationSheet(workbook.getSheet(sheetName), personId);
                        break;
                }

                // 更新进度
                processedSheets++;
                percent = 40 + (int)(60.0 * processedSheets / totalSheets);
                importProgressService.updateProgress(sessionId, percent,
                        "完成处理: " + sheetName, processedSheets, totalSheets);

            } catch (Exception e) {
                // 记录错误但不中断处理
                System.err.println("处理Sheet失败: " + sheetName + " - " + e.getMessage());
                importProgressService.updateProgress(sessionId, percent,
                        "处理失败: " + sheetName, processedSheets, totalSheets);
            }        }
        // 处理所有标准格式的Sheet
        /*
        importProgressService.updateProgress(sessionId, 55,"正在处理: 档案_全国驾驶人" );
        processDriverSheet(workbook.getSheet("档案_全国驾驶人"), personId);
        importProgressService.updateProgress(sessionId, 60,"正在处理: 档案_全国机动车" );
        processVehicleSheet(workbook.getSheet("档案_全国机动车"), personId);
        importProgressService.updateProgress(sessionId, 65,"正在处理: 档案_出入境证件" );
        processPassportSheet(workbook.getSheet("档案_出入境证件"), personId);
        importProgressService.updateProgress(sessionId, 70,"正在处理: 档案_婚姻信息" );
        processMarriageSheet(workbook.getSheet("档案_婚姻信息"), personId);
        importProgressService.updateProgress(sessionId, 75,"正在处理: 档案_机构法人信息" );
        processCompanySheet(workbook.getSheet("档案_机构法人信息"), personId);
        importProgressService.updateProgress(sessionId, 80,"正在处理: 档案_最高学历学位" );
        processEducationSheet(workbook.getSheet("档案_最高学历学位"), personId);
        importProgressService.updateProgress(sessionId, 85,"正在处理: 档案_机动车违章" );
        processViolationSheet(workbook.getSheet("档案_机动车违章"), personId);
        importProgressService.updateProgress(sessionId, 90,"正在处理: 档案_全部轨迹" );
        processTrajectorySheet(workbook.getSheet("档案_全部轨迹"), personId);
        importProgressService.updateProgress(sessionId, 95,"正在处理: 档案_出入境记录" );
        processEntryExitSheet(workbook.getSheet("档案_出入境记录"), personId); // 新增
        importProgressService.updateProgress(sessionId, 96,"正在处理: 档案_民航离港记录" );
        processAirlineSheet(workbook.getSheet("档案_民航离港记录"), personId); // 新增
        importProgressService.updateProgress(sessionId, 98,"正在处理: 档案_旅客住宿信息" );
        processAccommodationSheet(workbook.getSheet("档案_旅客住宿信息"), personId); // 新增
        */

    }

    private void processDriverSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<DriverArchive> list = new ArrayList<>();

            // 从第2行开始读取（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                DriverArchive driver = new DriverArchive();
                driver.setPersonId(personId);

                // 根据实体类字段逐个赋值
                driver.setName(getCellString(row, 0));                   // 姓名
                driver.setIdCard(getCellString(row, 1));                  // 身份证号码
                driver.setGender(getCellString(row, 2));                 // 性别
                driver.setBirthDate(getCellDate(row, 3));                // 出生日期
                driver.setIssuingAuthority(getCellString(row, 4));        // 发证机关
                driver.setFirstIssueDate(getCellDate(row, 5));           // 初次领证日期
                driver.setPermittedVehicleTypes(getCellString(row, 6));  // 准驾车型
                driver.setDocumentType(getCellString(row, 7));            // 证件种类
                driver.setNationality(getCellString(row, 8));            // 国籍/地区
                driver.setRegisteredAddress(getCellString(row, 9));      // 登记住所详址
                driver.setContactAddress(getCellString(row, 10));        // 联系住所详址
                driver.setTemporaryResidenceId(getCellString(row, 11));  // 暂住证编号
                driver.setPreviousPermittedTypes(getCellString(row, 12));// 原准驾车型
                driver.setValidityEnd(getCellDate(row, 13));             // 有效期止
                driver.setValidityStart(getCellDate(row, 14));           // 有效期起
                driver.setLicensePeriod(getCellString(row, 15));         // 驾驶证期限
                driver.setLicenseStatus(getCellString(row, 16));         // 驾驶证状态
                driver.setDemeritDate(getCellDate(row, 17));            // 驾驶证超分日期
                driver.setCumulativePoints(getCellInt(row, 18));        // 累积记分
                driver.setUpdateTime(getCellDateTime(row, 19));         // 更新时间

                list.add(driver);
            }

            if (!list.isEmpty()) {
                driverMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理驾驶人数据失败: " + e.getMessage());
        }
    }

    private void processVehicleSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<VehicleArchive> list = new ArrayList<>();

            // 从第2行开始读取（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                VehicleArchive vehicle = new VehicleArchive();
                vehicle.setPersonId(personId);

                // 根据实体类字段逐个赋值
                vehicle.setPlateType(getCellString(row, 0));               // 号牌种类
                vehicle.setPlateNumber(getCellString(row, 1));             // 号牌号码
                vehicle.setBrand(getCellString(row, 2));                   // 中文品牌
                vehicle.setVin(getCellString(row, 3));                     // 车辆识别代号
                vehicle.setVehicleType(getCellString(row, 4));              // 车辆类型
                vehicle.setColor(getCellString(row, 5));                   // 车身颜色
                vehicle.setIssuingAuthority(getCellString(row, 6));        // 发证机关
                vehicle.setFirstRegistrationDate(getCellDate(row, 7));     // 初次登记日期
                vehicle.setVehicleStatus(getCellString(row, 8));           // 机动车状态
                vehicle.setOwner(getCellString(row, 9));                   // 机动车所有人
                vehicle.setDocumentType(getCellString(row, 10));           // 证件类别
                vehicle.setDocumentNumber(getCellString(row, 11));         // 证件号码
                vehicle.setAddress(getCellString(row, 12));                // 住所地址
                vehicle.setTemporaryResidenceId(getCellString(row, 13));    // 暂住证编号
                vehicle.setTemporaryAddress(getCellString(row, 14));       // 暂住地址
                vehicle.setMortgageStatus(getCellString(row, 15));         // 是否抵押/质押
                vehicle.setVehicleFileNumber(getCellString(row, 16));      // 机动车档案编号
                vehicle.setEngineNumber(getCellString(row, 17));           // 机动车发动机号
                vehicle.setEngineModel(getCellString(row, 18));            // 机动车发动机型号
                vehicle.setEnergyType(getCellString(row, 19));             // 机动车能源种类
                vehicle.setEngineDisplacement(getCellString(row, 20));     // 机动车发动机排量
                vehicle.setEnginePower(getCellString(row, 21));            // 机动车发动机功率
                vehicle.setTotalWeight(getCellString(row, 22));            // 机动车总质量
                vehicle.setApprovedLoad(getCellString(row, 23));           // 机动车核定载质量
                vehicle.setApprovedPassengers(getCellString(row, 24));     // 机动车核定载客人数
                vehicle.setApprovedTowingWeight(getCellString(row, 25));    // 机动车准牵引总质量
                vehicle.setManufactureDate(getCellDate(row, 26));          // 出厂日期
                vehicle.setLicenseNumber(getCellString(row, 27));          // 机动车驾驶证号
                vehicle.setUpdateTime(getCellDateTime(row, 28));           // 更新时间

                list.add(vehicle);
            }

            if (!list.isEmpty()) {
                vehicleMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理机动车数据失败: " + e.getMessage());
        }
    }

    private void processPassportSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<PassportInfo> list = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                PassportInfo passport = new PassportInfo();
                passport.setPersonId(personId);

                passport.setName(getCellString(row, 0));                    // 姓名
                passport.setIdCard(getCellString(row, 1));                  // 身份证号码
                passport.setDocumentType(getCellString(row, 2));           // 证件种类
                passport.setDocumentNumber(getCellString(row, 3));         // 证件号码
                passport.setIssueDate(getCellDate(row, 4));                // 签发日期
                passport.setExpiryDate(getCellDate(row, 5));               // 截止日期
                passport.setDestination(getCellString(row, 6));           // 前往地国家/地区
                passport.setIssuingAuthority(getCellString(row, 7));        // 签发机关
                passport.setGender(getCellString(row, 8));                 // 性别
                passport.setEthnicity(getCellString(row, 9));              // 民族
                passport.setBirthDate(getCellDate(row, 10));               // 出生日期
                passport.setBirthPlace(getCellString(row, 11));           // 出生地国家/地区
                passport.setHouseholdLocation(getCellString(row, 12));     // 户口所在地
                passport.setPoliceStation(getCellString(row, 13));         // 所属派出所
                passport.setExitReason(getCellString(row, 14));           // 出境事由
                passport.setEntryTime(getCellDateTime(row, 15));           // 入库时间
                passport.setUpdateTime(getCellDateTime(row, 16));          // 更新时间

                list.add(passport);
            }

            if (!list.isEmpty()) {
                passportMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理出入境数据失败: " + e.getMessage());
        }
    }

    private void processMarriageSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<MarriageInfo> list = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                MarriageInfo marriage = new MarriageInfo();
                marriage.setPersonId(personId);

                // 根据实体类字段逐个赋值
                marriage.setMaleName(getCellString(row, 0));                // 男方姓名
                marriage.setMaleIdCard(getCellString(row, 1));              // 男方公民身份号码
                marriage.setFemaleName(getCellString(row, 2));              // 女方姓名
                marriage.setFemaleIdCard(getCellString(row, 3));            // 女方公民身份号码
                marriage.setRegistrationType(getCellString(row, 4));        // 登记类型
                marriage.setRegistrationDate(getCellDate(row, 5));          // 登记日期
                marriage.setRegistrationUnit(getCellString(row, 6));       // 登记单位
                marriage.setMaleNationality(getCellString(row, 7));         // 男方国籍/地区
                marriage.setMaleEthnicity(getCellString(row, 8));           // 男方民族
                marriage.setFemaleNationality(getCellString(row, 9));       // 女方国籍/地区
                marriage.setFemaleEthnicity(getCellString(row, 10));        // 女方民族

                list.add(marriage);
            }

            if (!list.isEmpty()) {
                marriageMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理婚姻数据失败: " + e.getMessage());
        }
    }

    private void processCompanySheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<CompanyInfo> list = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                CompanyInfo company = new CompanyInfo();
                company.setPersonId(personId);

                // 完整字段映射
                // 根据实体类字段逐个赋值
                company.setName(getCellString(row, 0));                     // 姓名
                company.setIdCard(getCellString(row, 1));                  // 证件号码
                company.setCompanyName(getCellString(row, 2));             // 机构名称
                company.setCompanyType(getCellString(row, 3));             // 机构类型
                company.setRegistrationDate(getCellDate(row, 4));          // 办证日期
                company.setAdministrativeDivision(getCellString(row, 5));  // 行政区划
                company.setBusinessScope(getCellString(row, 6));            // 经营范围
                company.setOrganizationCode(getCellString(row, 7));       // 机构代码
                company.setRegistrationDateOrg(getCellDate(row, 8));      // 注册日期
                company.setNewEconomicSector(getCellString(row, 9));      // 新经济行业
                company.setCommonDocuments(getCellString(row, 10));       // 常用证件
                company.setCancellationDate(getCellDate(row, 11));         // 作废日期
                company.setPostalCode(getCellString(row, 12));            // 邮政编码
                company.setCompanyAddress(getCellString(row, 13));         // 机构地址
                company.setEconomicType(getCellString(row, 14));          // 经济类型
                company.setInspectionPeriod(getCellDate(row, 15));        // 年检期限
                company.setInspectionDate(getCellDate(row, 16));          // 年检日期
                company.setChangeDate(getCellDate(row, 17));              // 变更日期

                list.add(company);
            }

            if (!list.isEmpty()) {
                companyMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理机构法人数据失败: " + e.getMessage());
        }
    }

    private void processEducationSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<EducationInfo> list = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                EducationInfo education = new EducationInfo();
                education.setPersonId(personId);

                /// 根据实体类字段逐个赋值
                education.setName(getCellString(row, 0));                   // 姓名
                education.setIdCard(getCellString(row, 1));                  // 身份证号码
                education.setHighestEducation(getCellString(row, 2));        // 最高学历
                education.setHighestDegree(getCellString(row, 3));           // 最高学位
                education.setGender(getCellString(row, 4));                 // 性别
                education.setEthnicity(getCellString(row, 5));              // 民族
                education.setBirthDate(getCellDate(row, 6));                // 出生日期

                list.add(education);
            }

            if (!list.isEmpty()) {
                educationMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理学历数据失败: " + e.getMessage());
        }
    }

    private void processViolationSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<VehicleViolation> list = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                VehicleViolation violation = new VehicleViolation();
                violation.setPersonId(personId);

                // 完整字段映射
                // 根据实体类字段逐个赋值
                violation.setParty(getCellString(row, 0));                  // 当事人
                violation.setLicenseNumber(getCellString(row, 1));        // 驾驶证号
                violation.setPlateNumber(getCellString(row, 2));           // 号牌号码
                violation.setViolationTime(getCellDateTime(row, 3));       // 违法时间
                violation.setViolationAddress(getCellString(row, 4));     // 违法地址
                violation.setViolationBehavior(getCellString(row, 5));     // 违法行为
                violation.setProcessingTime(getCellDateTime(row, 6));      // 处理时间
                violation.setProcessingAuthority(getCellString(row, 7));  // 处理机关
                violation.setPlateType(getCellString(row, 8));            // 号牌种类
                violation.setUpdateTime(getCellDateTime(row, 9));          // 更新时间

                list.add(violation);
            }

            // 违章数据量大，分批次插入
            if (!list.isEmpty()) {
                int batchSize = 500;
                int total = list.size();
                for (int i = 0; i < total; i += batchSize) {
                    int end = Math.min(i + batchSize, total);
                    List<VehicleViolation> subList = list.subList(i, end);
                    violationMapper.insertBatch(subList);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("处理违章数据失败: " + e.getMessage());
        }
    }
    private void processTrajectorySheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<TravelTrajectory> list = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                TravelTrajectory trajectory = new TravelTrajectory();
                trajectory.setPersonId(personId);

                // 根据实体类字段逐个赋值
                trajectory.setTitle(getCellString(row, 0));                // 标题
                trajectory.setContent(getCellString(row, 2));              // 内容
                //trajectory.setRecordTime(getCellDateTime(row, 2));         // 记录时间

                list.add(trajectory);
            }

            // 轨迹数据量大，分批次插入
            if (!list.isEmpty()) {
                int batchSize = 500;
                int total = list.size();
                for (int i = 0; i < total; i += batchSize) {
                    int end = Math.min(i + batchSize, total);
                    List<TravelTrajectory> subList = list.subList(i, end);
                    trajectoryMapper.insertBatch(subList);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("处理轨迹数据失败: " + e.getMessage());
        }
    }
    private void processEntryExitSheet1(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<EntryExitRecord> list = new ArrayList<>();

            // 从第2行开始读取（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                EntryExitRecord record = new EntryExitRecord();
                record.setPersonId(personId);

                // 根据实体类字段逐个赋值
                record.setName(getCellString(row, 0));                 // 姓名
                record.setNationality(getCellString(row, 1));          // 国籍/地区
                record.setGender(getCellString(row, 2));                // 性别
                record.setIdCard(getCellString(row, 3));                // 身份证号码
                record.setDocumentType(getCellString(row, 4));         // 证件类别
                record.setDocumentNumber(getCellString(row, 5));       // 证件号码
                //record.setBirthDate(getCellDate(row, 6));              // 出生日期
                record.setEntryExitTime(getCellDateTime(row, 7));      // 出入日期时间
                record.setEntryExitPort(getCellString(row, 9));        // 出入口岸
                record.setVisaType(getCellString(row, 10));            // 签证种类
                record.setVisaNumber(getCellString(row, 11));          // 签证号码
                record.setDestinationCountry(getCellString(row, 12));  // 前往/归来国家/地区
                record.setEntryExitType(getCellString(row, 13));       // 出入境类别
                record.setTransportationMode(getCellString(row, 14));  // 交通方式
                record.setVehicle(getCellString(row, 15));             // 交通工具
                record.setTourGroupNumber(getCellString(row, 16));      // 旅游团号
                record.setUpdateTime(new Date());                      // 更新时间

                list.add(record);
            }

            if (!list.isEmpty()) {
                entryExitMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理出入境记录失败: " + e.getMessage());
        }
    }
    private void processEntryExitSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) {
            System.out.println("出入境记录Sheet为空或没有数据，跳过处理");
            return;
        }

        try {
            System.out.println("===== 开始处理出入境记录Sheet =====");
            System.out.println("Sheet名称: " + sheet.getSheetName());
            System.out.println("数据行数: " + (sheet.getLastRowNum() + 1));

            List<EntryExitRecord> list = new ArrayList<>();

            // 打印标题行
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                StringBuilder headers = new StringBuilder("标题行: ");
                for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                    headers.append(getCellString(headerRow, i)).append(" | ");
                }
                System.out.println(headers.toString());
            }

            // 从第2行开始读取（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                EntryExitRecord record = new EntryExitRecord();
                record.setPersonId(personId);
                record.setUpdateTime(new Date());

                // 根据Excel列顺序设置字段
                record.setName(getCellString(row, 0));                 // 姓名
                record.setNationality(getCellString(row, 1));          // 国籍/地区
                record.setGender(getCellString(row, 2));               // 性别
                record.setIdCard(getCellString(row, 3));               // 身份证号码
                record.setDocumentType(getCellString(row, 4));          // 证件类别
                record.setDocumentNumber(getCellString(row, 5));        // 证件号码
                //record.setBirthDate(getCellDate(row, 6));              // 出生日期
                record.setEntryExitTime(getCellDateTime(row, 7));       // 出入日期时间
                record.setEntryExitPort(getCellString(row, 10));         // 出入口岸
                record.setVisaType(getCellString(row, 11));              // 签证种类
                record.setVisaNumber(getCellString(row, 12));           // 签证号码
                record.setDestinationCountry(getCellString(row, 13));   // 前往/归来国家/地区
                record.setEntryExitType(getCellString(row, 14));        // 出入境类别
                record.setTransportationMode(getCellString(row, 15));   // 交通方式
                record.setVehicle(getCellString(row, 16));             // 交通工具
                record.setTourGroupNumber(getCellString(row, 17));      // 旅游团号

                list.add(record);
            }

            if (!list.isEmpty()) {
                System.out.println("准备插入 " + list.size() + " 条出入境记录");
                int result = entryExitMapper.insertBatch(list);
                System.out.println("成功插入 " + result + " 条出入境记录");
            } else {
                System.out.println("出入境记录Sheet没有有效数据");
            }

        } catch (Exception e) {
            throw new RuntimeException("处理出入境记录失败: " + e.getMessage(), e);
        }
    }
    private void processAccommodationSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<AccommodationRecord> list = new ArrayList<>();

            // 从第2行开始读取（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                AccommodationRecord record = new AccommodationRecord();
                record.setPersonId(personId);

                // 根据图片中的表格结构逐个赋值
                record.setGuestName(getCellString(row, 0));           // 姓名
                record.setIdCard(getCellString(row, 1));              // 身份证号
                record.setDocumentNumber(getCellString(row, 2));      // 证件号码
                record.setCheckInTime(getCellDateTime(row, 3));       // 入住时间
                record.setCheckOutTime(getCellDateTime(row, 4));      // 离店时间
                record.setHotelName(getCellString(row, 5));           // 旅店名称

                // 根据用户描述，可能还有以下字段（需要根据实际Excel结构调整索引）
                record.setRoomNumber(getCellString(row, 6));          // 房间号码
                record.setHotelRegion(getCellString(row, 7));         // 旅店区划
                record.setHotelAddress(getCellString(row, 8));        // 旅店地址

                // 计算住宿天数（如果入住和离店时间都有）
                if (record.getCheckInTime() != null && record.getCheckOutTime() != null) {
                    long diffInMillies = Math.abs(record.getCheckOutTime().getTime() - record.getCheckInTime().getTime());
                    record.setStayDays((int) (diffInMillies / (1000 * 60 * 60 * 24)));
                }

                // 设置默认值
                record.setStatus("正常");
                record.setUpdateTime(new Date());

                list.add(record);
            }

            if (!list.isEmpty()) {
                accommodationMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理旅客住宿信息失败: " + e.getMessage());
        }
    }

    // ================== 辅助方法 ==================

    // 辅助方法：安全获取单元格字符串值
    private String getCellString1(Row row, int cellIndex) {
        if (row == null) return "";
        Cell cell = row.getCell(cellIndex);
        if (cell == null) return "";

        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return new SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
                    } else {
                        // 处理数字格式
                        double num = cell.getNumericCellValue();
                        if (num == (long) num) {
                            return String.valueOf((long) num);
                        } else {
                            return String.valueOf(num);
                        }
                    }
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    return cell.getCellFormula();
                default:
                    return cell.toString().trim();
            }
        } catch (Exception e) {
            return "";
        }
    }
    private void processAirlineSheet(Sheet sheet, Long personId) {
        if (sheet == null || sheet.getLastRowNum() <= 0) return;

        try {
            List<AirlineDeparture> list = new ArrayList<>();

            // 从第2行开始读取（跳过标题行）
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                AirlineDeparture departure = new AirlineDeparture();
                departure.setPersonId(personId);

                // 根据图片中的表格结构逐个赋值
                departure.setPassengerName(getCellString(row, 0));           // 旅客姓名
                departure.setIdCard(getCellString(row, 1));                  // 身份证号
                departure.setDocumentNumber(getCellString(row, 2));          // 证件号码
                departure.setFlightDate(getCellDate(row, 3));               // 航班日期
                departure.setDepartureAirport(getCellString(row, 4));        // 起飞港站
                departure.setArrivalAirport(getCellString(row, 5));          // 到达航站
                departure.setAirlineCompany(getCellString(row, 6));          // 航空公司

                // 第二张表格的字段（可能需要根据实际Excel结构调整索引）
                //departure.set(getCellString(row, 7));                 // 性别
                //departure.setBirthDate(getCellString(row, 8));               // 出生日期
                //departure.setDocumentType(getCellString(row, 9));            // 证件类型
                departure.setBirthPlace(getCellString(row, 22));             // 出生地当做出入境标识使用
                //departure.setFlightSuffix(getCellString(row, 11));           // 航班后缀
                departure.setPassengerSeat(getCellString(row, 17));          // 旅客座位
                departure.setDepartureTime(getCellDateTime(row, 18));        // 离港时间
                departure.setArrivalTime(getCellDateTime(row, 19));           // 进港时间
                departure.setDepartureCountry(getCellString(row, 20));        // 离港国家/地区
                departure.setArrivalCountry(getCellString(row, 21));         // 进港国家/地区

                // 其他字段（根据实际需要添加）
                departure.setFlightNumber(getCellString(row, 7));          // 航班号
                departure.setCheckInCounter(getCellString(row, 18));         // 值机柜台

                departure.setUpdateTime(new Date());                         // 更新时间

                list.add(departure);
            }

            if (!list.isEmpty()) {
                airlineMapper.insertBatch(list);
            }
        } catch (Exception e) {
            throw new RuntimeException("处理民航离港记录失败: " + e.getMessage());
        }
    }

    // 获取日期字段
    private Date getCellDate(Row row, int cellIndex) {
        String dateStr = getCellString(row, cellIndex);
        if (StringUtils.isEmpty(dateStr)) return null;

        try {
            // 尝试多种日期格式
            String[] dateFormats = {
                    "yyyyMMdd",      // 20280801
                    "yyyy-MM-dd",    // 2028-08-01
                    "yyyy/MM/dd",    // 2028/08/01
                    "yyyy年MM月dd日", // 2028年08月01日
                    "yyyy.MM.dd"     // 2028.08.01
            };

            for (String format : dateFormats) {
                try {
                    return new SimpleDateFormat(format).parse(dateStr);
                } catch (ParseException e) {
                    // 继续尝试下一种格式
                    continue;
                }
            }

            // 如果以上格式都不匹配，尝试自动识别
            return tryParseAnyFormat(dateStr);

        } catch (Exception e) {
            //log.warn("日期解析失败: {}, 原始字符串: {}", e.getMessage(), dateStr);
            return null;
        }
    }
    // 尝试自动识别日期格式
    private Date tryParseAnyFormat(String dateStr) {
        // 移除所有非数字字符
        String digitsOnly = dateStr.replaceAll("[^0-9]", "");

        if (digitsOnly.length() == 8) {
            // 可能是 yyyyMMdd 格式
            try {
                String formatted = digitsOnly.substring(0, 4) + "-" +
                        digitsOnly.substring(4, 6) + "-" +
                        digitsOnly.substring(6, 8);
                return new SimpleDateFormat("yyyy-MM-dd").parse(formatted);
            } catch (Exception e) {
                // 忽略异常，继续尝试其他方法
            }
        }

        // 最后尝试使用更宽松的解析
        try {
            return new SimpleDateFormat("yyyyMMdd").parse(digitsOnly);
        } catch (ParseException e) {
            return null;
        }
    }

    // 获取日期时间字段
    private Date getCellDateTime(Row row, int cellIndex) {
        String dateTimeStr = getCellString(row, cellIndex);
        if (StringUtils.isEmpty(dateTimeStr)) return null;

        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateTimeStr);
        } catch (Exception e) {
            return null;
        }
    }

    // 获取整数
    private Integer getCellInt(Row row, int cellIndex) {
        String numStr = getCellString(row, cellIndex);
        if (StringUtils.isEmpty(numStr)) return null;
        try {
            return Integer.parseInt(numStr);
        } catch (Exception e) {
            return null;
        }
    }

    // 获取浮点数
    private Double getCellDouble(Row row, int cellIndex) {
        String numStr = getCellString(row, cellIndex);
        if (StringUtils.isEmpty(numStr)) return null;
        try {
            return Double.parseDouble(numStr);
        } catch (Exception e) {
            return null;
        }
    }
    public List<PersonArchive> getSuspectsByCase(Long caseId) {
        return personMapper.selectByCaseId(caseId);
    }
    @Autowired
    private PersonPhonesMapper personPhonesMapper;

    @Autowired
    private DriverArchiveMapper driverArchiveMapper;

    @Autowired
    private VehicleArchiveMapper vehicleArchiveMapper;

    @Autowired
    private PassportInfoMapper passportInfoMapper;

    @Autowired
    private MarriageInfoMapper marriageInfoMapper;

    @Autowired
    private CompanyInfoMapper companyInfoMapper;

    @Autowired
    private EducationInfoMapper educationInfoMapper;

    @Autowired
    private VehicleViolationMapper vehicleViolationMapper;

    @Autowired
    private TravelTrajectoryMapper travelTrajectoryMapper;

    @Autowired
    private EntryExitRecordMapper entryExitRecordMapper;

    @Autowired
    private AirlineDepartureMapper airlineDepartureMapper;

    @Autowired
    private AccommodationRecordMapper accommodationRecordMapper;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPersonDetail(Long personId) {
        Map<String, Object> personDetail = new HashMap<>();

        // 1. 获取人员基本信息
        PersonArchive personArchive = personMapper.selectPersonArchiveById(personId);
        if (personArchive == null) {
            return null; // 人员不存在
        }
        personDetail.put("person", personArchive);

        // 2. 获取电话号码
        List<PersonPhones> phones = personPhonesMapper.selectByPersonId(personId);
        personDetail.put("phones", phones);

        // 3. 获取驾驶人信息
        List<DriverArchive> driverLicenses = driverArchiveMapper.selectByPersonId(personId);
        personDetail.put("driverLicenses", driverLicenses);

        // 4. 获取机动车信息
        List<VehicleArchive> vehicles = vehicleArchiveMapper.selectByPersonId(personId);
        personDetail.put("vehicles", vehicles);

        // 5. 获取出入境证件信息
        List<PassportInfo> passports = passportInfoMapper.selectByPersonId(personId);
        personDetail.put("passports", passports);

        // 6. 获取婚姻信息
        List<MarriageInfo> marriages = marriageInfoMapper.selectByPersonId(personId);
        personDetail.put("marriages", marriages);

        // 7. 获取机构法人信息
        List<CompanyInfo> companies = companyInfoMapper.selectByPersonId(personId);
        personDetail.put("companies", companies);

        // 8. 获取学历学位信息
        List<EducationInfo> educations = educationInfoMapper.selectByPersonId(personId);
        personDetail.put("educations", educations);

        // 9. 获取机动车违章信息
        List<VehicleViolation> violations = vehicleViolationMapper.selectByPersonId(personId);
        personDetail.put("violations", violations);

        // 10. 获取全部轨迹信息
        List<TravelTrajectory> trajectories = travelTrajectoryMapper.selectByPersonId(personId);
        personDetail.put("trajectories", trajectories);

        // 11. 获取出入境记录
        List<EntryExitRecord> entryExitRecords = entryExitRecordMapper.selectByPersonId(personId);
        personDetail.put("entryExitRecords", entryExitRecords);

        // 12. 获取民航离港记录
        List<AirlineDeparture> airlineDepartures = airlineDepartureMapper.selectByPersonId(personId);
        personDetail.put("airlineDepartures", airlineDepartures);

        // 13. 获取住宿记录
        List<AccommodationRecord> accommodations = accommodationRecordMapper.selectByPersonId(personId);
        personDetail.put("accommodations", accommodations);

        return personDetail;
    }
}