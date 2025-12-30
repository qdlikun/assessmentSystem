package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.PersonArchive;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PersonAnalysisMapper {
    PersonArchive selectBaseInfo(Long personId);
    int checkDriverLicenseConsistency(Long personId);
    int countPhones(Long personId);
    int countViolations(Long personId);
    int countEntryExit(Long personId);
    int countRecentHotelStays(@Param("personId") Long personId, @Param("days") int days);
    int countRecentTrajectories(@Param("personId") Long personId, @Param("days") int days);
    int countCompanies(Long personId);
    int countVehicles(Long personId);
    int countMarriages(Long personId);
    int countRecentFlights(@Param("personId") Long personId, @Param("days") int days);
    int countNightActivities(Long personId);
    //Double avgRoomRate(Long personId);
}
