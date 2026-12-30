# 露營區訂位系統

用 JavaFX 製作的露營區訂位程式，讓露營客選擇營位、日期與裝備，並自動計算費用。

## 操作影片

https://youtu.be/2tVFs624SkA

## 執行畫面

<img width="1031" height="806" alt="image" src="https://github.com/user-attachments/assets/0a4f07e2-6852-4b86-b5f6-68b0bd31de83" />




## 輸入錯誤時的提醒
<img width="481" height="338" alt="image" src="https://github.com/user-attachments/assets/45a6d014-b831-4cdd-9062-d1dbc9bb6379" />

## 功能

- 選擇營位（6 種），輸入晚數與人數，自動計算費用
- 新功能一：週五、週六晚自動加價 300 元
- 新功能二：裝備租借（帳篷、睡袋組、天幕），依晚數計費
- 新功能三：訂位清單可取消，同營位日期重疊時無法訂位
- 輸入文字、超過人數上限或選到過去日期時，顯示紅字提醒

## 程式架構

- `App.java`：主程式，建立畫面和處理事件
- `Campsite.java`：營位資料與住宿費計算
- `Booking.java`：訂位紀錄、資料檢查、總額與日期重疊判斷
- `style.css`：畫面的樣式

## 作者

資管一甲-李泳邑
