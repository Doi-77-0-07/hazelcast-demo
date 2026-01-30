# Spring Boot & Hazelcast: Demo sử dụng Near Cache

Đây là một dự án demo đơn giản minh họa cách tích hợp Hazelcast với Spring Boot. Dự án tập trung vào việc sử dụng Hazelcast như một cụm (cluster) bộ nhớ đệm phân tán (distributed cache) ở chế độ nhúng (embedded mode) và cấu hình **Near Cache** để tối ưu hóa hiệu suất cho các hoạt động đọc dữ liệu thường xuyên.

## Các công nghệ sử dụng

- **Java 21**
- **Spring Boot 3.x**
- **Maven**
- **Hazelcast 5.x**

## Tính năng chính

1.  **Hazelcast Embedded Mode**: Mỗi thực thể (instance) của ứng dụng Spring Boot sẽ khởi tạo và tham gia vào một cụm Hazelcast. Điều này tạo thành một cụm dữ liệu phân tán mà không cần một server Hazelcast riêng biệt.
2.  **Distributed Map (`IMap`)**: Sử dụng `IMap` của Hazelcast để lưu trữ cài đặt của người dùng (`UserSetting`). Dữ liệu được phân tán và sao lưu trên các thành viên (node) khác nhau trong cụm.
3.  **Near Cache**: Cấu hình Near Cache cho `IMap` chứa cài đặt người dùng.
    -   **Mục đích**: Giảm độ trễ khi truy cập dữ liệu bằng cách lưu một bản sao của các mục dữ liệu thường xuyên truy cập ngay trên bộ nhớ của thành viên (node) đã yêu cầu chúng.
    -   **Cơ chế**: Khi một node đọc một mục từ `IMap`, mục đó sẽ được lưu vào Near Cache của node đó. Các lần đọc tiếp theo cho cùng một mục sẽ được phục vụ trực tiếp từ Near Cache, nhanh hơn nhiều so với việc truy cập qua mạng tới node chính chứa dữ liệu.
    -   **Vô hiệu hóa (Invalidation)**: Near Cache được cấu hình với `invalidateOnChange=true`. Khi dữ liệu trong `IMap` bị thay đổi (cập nhật hoặc xóa), một sự kiện vô hiệu hóa sẽ được gửi đến tất cả các node khác để xóa mục tương ứng khỏi Near Cache của chúng, đảm bảo tính nhất quán của dữ liệu.
4.  **Distributed Topic (`ITopic`)**: Sử dụng `ITopic` để phát đi thông báo (broadcast) mỗi khi có một cài đặt được cập nhật. Các dịch vụ khác có thể lắng nghe chủ đề này để phản ứng với sự thay đổi.

## Cấu trúc dự án

```
src/main/java/com/example/hazelcast/demo
├── config
│   └── HazelcastConfig.java      # Cấu hình programmatically cho Hazelcast instance, Map, và Near Cache.
├── model
│   ├── SettingChangedEvent.java  # Đối tượng sự kiện khi cài đặt thay đổi.
│   └── UserSetting.java          # Đối tượng dữ liệu cài đặt người dùng.
└── service
    └── UserSettingService.java   # Service để tương tác với Hazelcast Map và Topic.
```

### Phân tích `HazelcastConfig.java`

- **Cluster Name**: `settings-cluster`.
- **Map `user-settings`**:
  - `timeToLiveSeconds`: 3600 (1 giờ) - Dữ liệu trong map sẽ tự động bị xóa sau 1 giờ.
  - `backupCount`: 1 - Mỗi mục dữ liệu sẽ có 1 bản sao lưu trên một node khác trong cụm.
- **Near Cache cho `user-settings`**:
  - `timeToLiveSeconds`: 300 (5 phút) - Dữ liệu trong Near Cache sẽ hết hạn sau 5 phút.
  - `invalidateOnChange`: `true` - Đảm bảo Near Cache được cập nhật khi dữ liệu gốc thay đổi.
- **Network Discovery**:
  - Sử dụng cơ chế TCP/IP để các node tìm thấy nhau.
  - Cấu hình mặc định để các node chạy trên cùng một máy (`127.0.0.1`) có thể tự động tạo thành một cụm.

## Cách chạy thử nghiệm

### Yêu cầu

- JDK 21 hoặc cao hơn.
- Maven.

### Các bước

1.  **Clone dự án**:
    ```bash
    git clone https://github.com/Doi-77-0-07/hazelcast-demo.git
    cd hazelcast-demo
    ```

2.  **Build dự án**:
    ```bash
    mvn clean install
    ```

3.  **Chạy nhiều thực thể (instance) của ứng dụng**:

    Để thấy được hoạt động của cụm Hazelcast, bạn cần chạy ít nhất hai thực thể của ứng dụng. Vì Hazelcast được cấu hình để tự động tăng cổng (`setPortAutoIncrement(true)`), bạn có thể chạy chúng trên cùng một máy.

    Mở hai cửa sổ terminal riêng biệt.

    -   **Terminal 1 (Node 1)**:
        ```bash
        mvn spring-boot:run
        ```
        Bạn sẽ thấy log cho thấy một thành viên Hazelcast đã khởi động, ví dụ trên cổng 5701.

    -   **Terminal 2 (Node 2)**:
        ```bash
        mvn spring-boot:run
        ```
        Thực thể thứ hai sẽ khởi động trên một cổng khác (ví dụ: 5702) và tự động tham gia vào cụm với node đầu tiên. Bạn sẽ thấy log cho thấy cụm hiện có 2 thành viên.

4.  **Tương tác với ứng dụng**:

    Bạn có thể tạo một REST Controller để gọi các phương thức trong `UserSettingService` và quan sát hoạt động của Near Cache.

    -   **Ví dụ**:
        -   Gọi API để cập nhật một `UserSetting` trên **Node 1**.
        -   Gọi API để đọc `UserSetting` đó trên **Node 2**. Lần đầu tiên, nó sẽ đọc từ cụm.
        -   Gọi lại API đọc trên **Node 2**. Lần này, dữ liệu sẽ được lấy từ Near Cache của Node 2, và bạn sẽ thấy tốc độ phản hồi nhanh hơn đáng kể (có thể kiểm tra qua log thời gian xử lý).
        -   Cập nhật lại `UserSetting` đó trên **Node 1**.
        -   Gọi lại API đọc trên **Node 2**. Do cơ chế `invalidateOnChange`, Near Cache đã bị vô hiệu hóa, nên lần đọc này sẽ lại lấy dữ liệu từ cụm để đảm bảo tính nhất quán.

## Kết luận

Dự án này là một điểm khởi đầu tốt để hiểu cách Hazelcast hoạt động trong môi trường Spring Boot và làm thế nào để tận dụng Near Cache để xây dựng các ứng dụng có hiệu suất cao và khả năng mở rộng tốt.
