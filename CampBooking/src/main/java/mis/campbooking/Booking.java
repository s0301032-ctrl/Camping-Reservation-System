package mis.campbooking;

import java.time.LocalDate;

/** 一筆訂位紀錄；建立時檢查資料是否合理 */
public class Booking {
    public static final int MAX_NIGHTS = 14;

    private final Campsite site;
    private final LocalDate checkIn;
    private final int nights;
    private final int people;
    private final String gear;  // 租借裝備名稱
    private final int total;

    public Booking(Campsite site, LocalDate checkIn, int nights, int people,
                   String gear, int gearPerNight) {
        if (checkIn == null || checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("請選擇今天以後的入住日期");
        }
        if (nights < 1 || nights > MAX_NIGHTS) {
            throw new IllegalArgumentException("晚數需為 1 到 " + MAX_NIGHTS);
        }
        if (people < 1 || people > site.getCapacity()) {
            throw new IllegalArgumentException("此營位人數需為 1 到 " + site.getCapacity());
        }
        this.site = site;
        this.checkIn = checkIn;
        this.nights = nights;
        this.people = people;
        this.gear = gear;
        this.total = site.getStayCost(checkIn, nights) + gearPerNight * nights;
    }

    /** 同一營位且住宿日期重疊 */
    public boolean overlaps(Booking other) {
        return site == other.site
                && checkIn.isBefore(other.checkIn.plusDays(other.nights))
                && other.checkIn.isBefore(checkIn.plusDays(nights));
    }

    public int getTotal() { return total; }

    @Override
    public String toString() {
        return String.format("%s｜%s 起 %d 晚｜%d 人%n裝備：%s｜%,d 元",
                site.getName(), checkIn, nights, people, gear, total);
    }
}
