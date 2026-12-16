## Campaign Aggregator (Java Console)

Ứng dụng console viết bằng Java dùng để đọc file CSV dung lượng lớn, tổng hợp dữ liệu (aggregate) theo `campaign_id`, sau đó tính toán và xuất ra 2 file báo cáo: `top10_ctr.csv` và `top10_cpa.csv`.

---

## 1. Yêu cầu hệ thống

* **JDK:** 17 trở lên
* **Maven:** 3.8 trở lên
* **Thư viện:** Apache Commons CSV

---

## 2. Thiết kế xử lý

Quy trình xử lý dữ liệu của ứng dụng được tối ưu hóa cho các tập dữ liệu lớn qua 4 bước chính:

1. **Đọc dữ liệu (Streaming):** Sử dụng **Apache Commons CSV** để đọc tuần tự từng bản ghi (record) từ file đầu vào, giúp tiết kiệm bộ nhớ RAM.
2. **Gom nhóm & Cộng dồn:** Sử dụng cấu trúc `HashMap<String, CampaignStats>` để gom nhóm các bản ghi theo `campaign_id` và cộng dồn các chỉ số (impressions, clicks, conversions, spend...).
3. **Lọc Top 10:** Sử dụng `PriorityQueue` (Min-Heap/Max-Heap) để duy trì tối đa 10 campaign có chỉ số **CTR** (cao nhất) và **CPA** (thấp nhất) tốt nhất với độ phức tạp thời gian tối ưu.
4. **Sắp xếp & Xuất file:** Sắp xếp lại danh sách 10 kết quả cuối cùng theo thứ tự chuẩn xác và ghi ra các file CSV tương ứng.

---

## 3. Cấu trúc Project

```text
teachnical_exam/
├── pom.xml
├── ad_data.csv
├── results/
└── src/main/java/org/example/
    ├── Main.java
    ├── comparators/
    │   └── CampaignComparators.java
    ├── models/
    │   └── CampaignStats.java
    ├── services/
    │   └── AggregationService.java
    └── utils/
        ├── CsvReader.java
        └── CsvWriter.java
```

---

## 4. Cấu hình Maven

Thêm dependency **Apache Commons CSV** vào file `pom.xml` để hỗ trợ việc đọc và ghi file CSV:

```xml
<dependencies>
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-csv</artifactId>
        <version>1.14.1</version>
    </dependency>
</dependencies>
```

---

## 5. Hướng dẫn Build và Chạy

### Build project
Sử dụng Maven để đóng gói ứng dụng thành file `.jar`:
```bash
mvn clean package
```

### Chạy ứng dụng
Thực thi file `.jar` vừa tạo kèm theo tham số đường dẫn file đầu vào (`--input`) và thư mục lưu kết quả (`--output`):
```bash
java -jar target/aggregator.jar --input ad_data.csv --output results
```