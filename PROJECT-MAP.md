# HamsterPOS — แผนที่โปรเจกต์

แอปขายหน้าร้าน Android เครื่องเดียว ใช้ออฟไลน์ได้ (Kotlin, Compose, Room)

## โครง (ใต้ app/src/main/java/com/example/hamsterpos/)
| โฟลเดอร์ | หน้าที่ |
|---|---|
| ui/screen/<เรื่อง>/ | หน้าจอ + ViewModel: sales, summary, product, expense, shop, settings, setup, main |
| ui/components/ | ชิ้นส่วนที่ใช้หลายหน้า |
| ui/ | AppViewModelProvider, Formats, LoadState |
| domain/ | กติกาเป็น Kotlin ล้วน: เงิน บิล QR พร้อมเพย์ CSV ช่วงวัน |
| domain/sale/ | CompleteSaleWorkflow |
| domain/repository/ | interface ของข้อมูล |
| data/ | Room: model, dao, repository ตัวจริง |
| services/ | อ่านแจ้งเตือนธนาคาร (ยังไม่ต่อกับหน้าขาย) |

ทิศทาง: ui → domain ← data (domain ใช้ได้แค่ data/model จาก data)

## ที่ตัดสินใจแล้ว
- เงินเป็นสตางค์ (Long) แปลงและแสดงผ่าน domain/Money.kt
- MVVM + Repository, ต่อ dependency เองใน AppViewModelProvider (ไม่ใช้ Hilt/Koin)
- Workflow ใช้เฉพาะงานหลายขั้น เช่นปิดการขาย ไม่ใช้กับ CRUD
- บิลที่กำลังคิดอยู่ใน SalesViewModel (หายเมื่อแอปถูกปิด)
- ข้อความบนจออยู่ใน res/values/strings.xml
- schema export อยู่ใน app/schemas/ (เวอร์ชันปัจจุบัน 3)

## ยังค้าง
- บิลร่างลงฐานข้อมูล, สำรองข้อมูล, เทสต์ migration บนเครื่อง
- ยกเลิกบิล/คืนเงิน, เงินทอน, ตรวจเงินเข้าอัตโนมัติ, ทางเข้าหน้าขอสิทธิ์, ปุ่มพรีเมียม
- สีที่ฝังในหน้าจอ
- ชื่อแพ็กเกจ com.example ต้องเปลี่ยนก่อนลง Play Store
