package DATN.carviet.com.common.utils;
import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
public class Utils {
  private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
  private static final DateTimeFormatter TIME_FORMATTER_END_TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
  private static final TimeZone GMT_PLUS_7 = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
  private static final ZoneId ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");
  private static final ZoneOffset OFFSET = ZoneOffset.ofHours(7);
  public static Date convertStringToDate(String date, String typeFormat) {
    try {
      SimpleDateFormat formatter = new SimpleDateFormat(typeFormat, Locale.ENGLISH);
      return formatter.parse(date);
    } catch (Exception e) {
      return null;
    }
  }
  public static String dateToString(Date date, String typeFormat){
    SimpleDateFormat dateFormat = new SimpleDateFormat(typeFormat);
    TimeZone timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh"); // Đặt múi giờ thành UTC+7
    dateFormat.setTimeZone(timeZone);
    return dateFormat.format(date);
  }

  public static String localDateToString(LocalTime time, String typeFormat) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(typeFormat);
    return time.format(formatter);
  }

  public static String stringToString(String request) {
    SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    SimpleDateFormat outputDateFormat = new SimpleDateFormat("dd/MM/yyyy");
    Date date = null;
    try {
      date = inputDateFormat.parse(request);
    } catch (
      ParseException e) {
      throw new RuntimeException(e);
    }
    String createDate;
    return createDate = outputDateFormat.format(date);
  }

  public static List<String> getGroupIds(String startMonth, String endMonth) {
    int startYearConvert = Integer.parseInt(startMonth.substring(0, 4));
    int startMonthConvert = Integer.parseInt(startMonth.substring(4));
    int endYearConvert = Integer.parseInt(endMonth.substring(0, 4));
    int endMonthConvert = Integer.parseInt(endMonth.substring(4));

    List<String> groupIds = new ArrayList<>();

    for (int year = startYearConvert; year <= endYearConvert; year++) {
      int monthStart = (year == startYearConvert) ? startMonthConvert : 1;
      int monthEnd = (year == endYearConvert) ? endMonthConvert : 12;

      for (int month = monthStart; month <= monthEnd; month++) {
        String formattedDate = String.format("%04d%02d", year, month);
        groupIds.add(formattedDate);
      }
    }
    return groupIds;
  }

  public static List<String> getGroupIdsV2(String startDay, String endDay) {
    int startYearConvert = Integer.parseInt(startDay.substring(0, 4));
    int startMonthConvert = Integer.parseInt(startDay.substring(4, 6));
    int endYearConvert = Integer.parseInt(endDay.substring(0, 4));
    int endMonthConvert = Integer.parseInt(endDay.substring(4, 6));

    List<String> groupIds = new ArrayList<>();

    for (int year = startYearConvert; year <= endYearConvert; year++) {
      int monthStart = (year == startYearConvert) ? startMonthConvert : 1;
      int monthEnd = (year == endYearConvert) ? endMonthConvert : 12;

      for (int month = monthStart; month <= monthEnd; month++) {
        String formattedDate = String.format("%04d%02d", year, month);
        groupIds.add(formattedDate);
      }
    }
    return groupIds;
  }

  public static Date convertStringToDateNoTimeZone(String date, String typeFormat) {
    try {
      SimpleDateFormat formatter = new SimpleDateFormat(typeFormat, Locale.ENGLISH);
      return formatter.parse(date);
    } catch (Exception e) {
      return null;
    }
  }

//  public static String getName(Authentication authentication) {
//    Object principal = authentication.getPrincipal();
//    Object claims = ((Jwt) principal).getClaims().get("name");
//    return claims.toString();
//  }

  public static String creatExportExcelFolderS3(){
    Date newDate = new Date();
    // Chuyển đối tượng Date sang Calendar
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(newDate);
    //Tạo ra thư mục theo năm/tháng/trường
    int monthInt = calendar.get(Calendar.MONTH) + 1;
    String month = "thang-" + monthInt;
    String year = "nam-" + calendar.get(Calendar.YEAR);
    return "export-excel-" + year + "/" + month;
  }

  public static Date convertStartDate(String startDateStr) throws ParseException {
    LocalDate localDate = LocalDate.parse(startDateStr); // Parse dạng "yyyy-MM-dd"
    ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZONE_ID); // 00:00:00 tại GMT+7
    return Date.from(zonedDateTime.toInstant()); // Convert thành java.util.Date
  }

  public static Date convertEndDate(String endDateStr) throws ParseException {
    LocalDate localDate = LocalDate.parse(endDateStr); // Parse chuỗi "yyyy-MM-dd" thành LocalDate
    ZonedDateTime zonedDateTime = localDate.atTime(23, 59, 59).atZone(ZONE_ID); // Set 23:59:59 GMT+7
    return Date.from(zonedDateTime.toInstant()); // Convert thành java.util.Date
  }

  public static LocalTime convertToLocalTime(String timeStr) {
//    log.info("timeStr: " + timeStr);
    // Chuyển đổi chuỗi thời gian thành LocalTime
    LocalTime time = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm:ss"));

    // Chuyển LocalTime thành ZonedDateTime ở múi giờ UTC+7 (Giờ Việt Nam)
//    ZonedDateTime vietnamTime = time.atDate(java.time.LocalDate.now()).atZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    // Chuyển ZonedDateTime thành UTC
//    ZonedDateTime utcTime = vietnamTime.withZoneSameInstant(ZoneId.of("UTC"));

    // Trả về giờ UTC
//    return vietnamTime.toLocalTime();
//    log.info("time: " + time);
    return time;
  }

  public static LocalTime convertToLocalTimeEnd(String timeStr, int durationMedia) {
//    log.info("timeStr end: " + timeStr);
    // Chuyển đổi chuỗi thời gian thành LocalTime
    LocalTime time = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm:ss"));

    // Đặt giây là 0 nếu là thời gian bắt đầu, nếu không thì đặt giây là 59
    time = time.plusSeconds(durationMedia);

    // Chuyển LocalTime thành ZonedDateTime ở múi giờ UTC+7 (Giờ Việt Nam)
//    ZonedDateTime vietnamTime = time.atDate(java.time.LocalDate.now()).atZone(ZoneId.of("Asia/Ho_Chi_Minh"));

    // Chuyển ZonedDateTime thành UTC
//    ZonedDateTime utcTime = vietnamTime.withZoneSameInstant(ZoneId.of("UTC"));

    // Trả về giờ UTC
//    log.info("time end: " + time);
    return time;
  }

  public static LocalTime calculateEndTime(String startTimeBreak, int durationMedia) {
    // Parse String thành LocalTime
    LocalTime startTime = LocalTime.parse(startTimeBreak, TIME_FORMATTER_END_TIME);

    // Cộng thêm số giây
    return startTime.plusSeconds(durationMedia);
  }
}
