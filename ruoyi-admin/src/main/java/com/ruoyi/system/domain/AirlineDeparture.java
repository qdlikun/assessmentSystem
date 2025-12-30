package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("t_airline_departure")
public class AirlineDeparture {
    @TableId
    private Long id;
    
    @TableField("person_id")
    private Long personId;
    
    @TableField("passenger_name")
    private String passengerName;
    
    @TableField("id_card")
    private String idCard;
    
    @TableField("document_number")
    private String documentNumber;
    
    @TableField("flight_date")
    private Date flightDate;
    
    @TableField("departure_airport")
    private String departureAirport;
    
    @TableField("arrival_airport")
    private String arrivalAirport;
    
    @TableField("airline_company")
    private String airlineCompany;
    
    private String gender;
    
    @TableField("birth_date")
    private String birthDate;
    
    @TableField("document_type")
    private String documentType;
    
    @TableField("birth_place")
    private String birthPlace;
    
    @TableField("flight_suffix")
    private String flightSuffix;
    
    @TableField("passenger_seat")
    private String passengerSeat;
    
    @TableField("departure_time")
    private Date departureTime;
    
    @TableField("arrival_time")
    private Date arrivalTime;
    
    @TableField("departure_country")
    private String departureCountry;
    
    @TableField("arrival_country")
    private String arrivalCountry;
    
    @TableField("flight_number")
    private String flightNumber;
    
    @TableField("check_in_counter")
    private String checkInCounter;
    
    @TableField("ticket_number")
    private String ticketNumber;
    
    @TableField("booking_reference")
    private String bookingReference;
    
    @TableField("travel_class")
    private String travelClass;
    
    @TableField("fare_basis")
    private String fareBasis;
    
    @TableField("baggage_allowance")
    private String baggageAllowance;
    
    @TableField("special_requests")
    private String specialRequests;
    
    private String status;
    
    @TableField("created_at")
    private Date createdAt;
    
    @TableField("update_time")
    private Date updateTime;
}