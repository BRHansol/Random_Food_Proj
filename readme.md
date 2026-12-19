# 🍜 Random Food — แอปสุ่มเมนูอาหาร "กินอะไรดี?"

แอป Android ช่วยตัดสินใจเวลาไม่รู้จะกินอะไร เลือกหมวดอาหาร ติ๊กเมนูที่สนใจ แล้วกดสุ่มได้เลย

## ฟีเจอร์
- สุ่มเมนูตามหมวด: อาหารคลีน ไทย ญี่ปุ่น เจ จีน และอิตาลี
- เลือกเฉพาะเมนูที่อยากให้เข้ารอบสุ่ม (ต้องเลือกอย่างน้อย 1 รายการ)
- ผลลัพธ์พร้อมปุ่ม "สุ่มอีกครั้ง" และ "เพิ่มในรายการโปรด"
- รายการโปรด และประวัติการสุ่ม
- เมนูของคุณ: สร้างลิสต์เมนูเองและเลือกไอคอน

## Tech stack
Kotlin · Android (minSdk 24, targetSdk 36) · Material Components · ViewModel / LiveData · Firebase Firestore · Firebase Auth · Gradle (Kotlin DSL)

## วิธีรัน
1. เปิดโปรเจกต์ด้วย Android Studio
2. สร้างโปรเจกต์ใน [Firebase Console](https://console.firebase.google.com) เพิ่มแอปแพ็กเกจ `com.example.random_food_proj` แล้วดาวน์โหลด `google-services.json` ไปวางที่ `app/`
3. สร้าง collection ชื่อ `foods` ใน Firestore โดยแต่ละเอกสารมีฟิลด์ `name` และ `category` (ชื่อหมวดตรงกับในแอป เช่น `อาหารไทย`)
4. กด Sync Gradle แล้ว Run บน emulator หรือเครื่องจริง

## โครงสร้างโปรเจกต์
```
app/src/main/java/com/example/random_food_proj/
├── MainActivity / HomeActivity   หน้าเริ่มต้นและหน้าหลัก (เลือกหมวด)
├── RandomActivity                เลือกเมนูและสุ่ม
├── ResultRandomActivity          แสดงผลที่สุ่มได้
├── favorite / HistoryActivity    รายการโปรด / ประวัติ
├── MymenuList / AddMenuActivity  เมนูของคุณ
└── data/, ui/food/               Repository, Adapter, ViewModel
```

## ผู้พัฒนา
- BRHansol — หน้าหลัก ระบบสุ่มเมนู หน้าผลลัพธ์ ตัวกรอง และฐานข้อมูล Firestore
- กมลพร เกตุแก้ว (gumaichopcode) — เมนูของคุณ รายการโปรด ประวัติ และโปรไฟล์
