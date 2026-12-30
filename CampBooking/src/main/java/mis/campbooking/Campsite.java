package mis.campbooking;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** 一個營位的資料與住宿費計算 */
public class Campsite {
    public static final int HOLIDAY_EXTRA = 300; // 週五、週六晚加價

    private final String name;
    private final int price;       // 平日每晚價格
    private final int capacity;    // 人數上限
    private final String image;

    public Campsite(String name, int price, int capacity, String image) {
        this.name = name;
        this.price = price;
        this.capacity = capacity;
        this.image = image;
    }

    /** 逐晚累加住宿費 */
    public int getStayCost(LocalDate checkIn, int nights) {
        int total = 0;
        for (int i = 0; i < nights; i++) {
            DayOfWeek day = checkIn.plusDays(i).getDayOfWeek();
            boolean holiday = day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY;
            total += holiday ? price + HOLIDAY_EXTRA : price;
        }
        return total;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getCapacity() { return capacity; }
    public String getImage() { return image; }
}
