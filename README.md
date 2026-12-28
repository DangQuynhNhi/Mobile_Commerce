# Mobile Commerce — Talent_K24411

Dự án Android gồm 2 chức năng chính khởi chạy từ `MainFunctionActivity`:

## 1. Calculator App (Máy tính cầm tay)
- **Source:** `app/src/main/java/com/dangquynhnhi/talent_k24411/CalculatorActivity.java`
- **Layout:** `app/src/main/res/layout/activity_calculator.xml`
- **Tính năng:**
  - Màn hình hiển thị 2 dòng (biểu thức & kết quả tự co chữ).
  - Các phép toán cơ bản (`+`, `−`, `×`, `÷`), tính nối tiếp và lặp phép tính khi nhấn `=`.
  - Phép toán nâng cao: `%`, `1/x`, `x²`, `√x`, `+/−`, `CE`, `C`, `⌫`.
  - Bộ nhớ máy tính cầm tay đầy đủ: `MC`, `MR`, `M+`, `M−`, `MS`, `M▾` (hộp thoại xem và gọi lại bộ nhớ).

## 2. Tax Amount Full Topping (Tính thuế TNCN Việt Nam 2026)
- **Source:** `app/src/main/java/com/dangquynhnhi/talent_k24411/AmountTaxActivity.java`
- **Layout:** `app/src/main/res/layout/activity_amount_tax.xml`
- **Tính năng:**
  - **Thuế đơn giản (`Tax Simple`):** tính theo biểu thuế lũy tiến từng phần 5 bậc năm 2026.
  - **Thuế đầy đủ (`Tax Full`):**
    - Khấu trừ bảo hiểm bắt buộc của người lao động (10.5%): BHXH 8% & BHYT 1.5% (trần 50.6 triệu), BHTN 1% (trần theo Vùng I–IV năm 2026).
    - Giảm trừ gia cảnh: bản thân 15.5 triệu/tháng, người phụ thuộc 6.2 triệu/tháng/người.
    - Hiển thị chi tiết từng khoản khấu trừ, thu nhập tính thuế, thuế TNCN và lương Net.
  - Hỗ trợ đa ngôn ngữ (Tiếng Việt, Tiếng Anh, Tiếng Pháp) và hộp thoại xác nhận thoát (`processCloseActivity`).
