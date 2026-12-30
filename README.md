# Mobile Commerce — Tax Amount Full Topping (Talent_K24411)

Ứng dụng Android tính thuế TNCN Việt Nam năm 2026 khởi chạy trực tiếp từ `AmountTaxActivity`.

## Tax Amount Full Topping (Tính thuế TNCN Việt Nam 2026)
- **Source:** `app/src/main/java/com/dangquynhnhi/talent_k24411/AmountTaxActivity.java`
- **Layout:** `app/src/main/res/layout/activity_amount_tax.xml`
- **Tính năng:**
  - **Thuế đơn giản (`Tax Simple`):** tính theo biểu thuế lũy tiến từng phần 5 bậc năm 2026.
  - **Thuế đầy đủ (`Tax Full`):**
    - Khấu trừ bảo hiểm bắt buộc của người lao động (10.5%): BHXH 8% & BHYT 1.5% (trần 50.6 triệu), BHTN 1% (trần theo Vùng I–IV năm 2026).
    - Giảm trừ gia cảnh: bản thân 15.5 triệu/tháng, người phụ thuộc 6.2 triệu/tháng/người.
    - Hiển thị chi tiết từng khoản khấu trừ, thu nhập tính thuế, thuế TNCN và lương Net.
  - Hỗ trợ đa ngôn ngữ (Tiếng Việt, Tiếng Anh, Tiếng Pháp) và hộp thoại xác nhận thoát (`processCloseActivity`).
