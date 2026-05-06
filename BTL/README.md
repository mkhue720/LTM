# BTL LTM - Quan Ly Phong Ban Va Nhan Vien

Ung dung Java TCP client-server quan ly phong ban va nhan vien, su dung MySQL.

## 1) Cong nghe

- Java 17
- Maven project (pom.xml)
- MySQL 8.x
- TCP Socket
- Client GUI: Java Swing

## 2) Cau truc chinh

- `src/main/java/com/ltm/btl/MainServer.java`: diem vao chay server TCP
- `src/main/java/com/ltm/btl/MainClient.java`: diem vao chay client (GUI mac dinh)
- `src/main/java/com/ltm/btl/client/ClientSwingApp.java`: giao dien desktop Swing
- `src/main/resources/application.properties`: cau hinh DB va port server
- `database/schema.sql`: tao CSDL va bang

## 3) Yeu cau moi truong

1. Cai Java JDK 17
2. Cai MySQL 8.x va khoi dong MySQL Server
3. Tao schema/bang bang file SQL:
   - Mo MySQL client (Workbench/CLI)
   - Chay noi dung trong `database/schema.sql`

## 4) Cau hinh ket noi

Sua file `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/ltm_btl?useSSL=false&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8
db.user=root
db.password=
server.port=5000
```

Luu y:
- `db.user`, `db.password` phai dung voi tai khoan MySQL may ban.
- `server.port` la cong TCP client se ket noi.

## 5) Cach chay du an

### Cach A - Chay bang IDE (de nhat)

1. Mo project.
2. Chay class `com.ltm.btl.MainServer` truoc.
3. Chay class `com.ltm.btl.MainClient` sau.
4. Tren GUI client:
   - Nhap `Host` (thuong la `localhost`) va `Port` (vd `5000`)
   - Bam `Ket noi`
   - Su dung cac tab:
     - `Xoa du lieu`: xoa nhan vien / xoa phong ban
     - `Phong ban`: tai danh sach phong ban

### Cach B - Chay bang Maven CLI

Neu may da cai Maven va co lenh `mvn`:

```bash
mvn -DskipTests compile
```

Sau do chay server/client tu IDE hoac tao command Java tuy moi truong.

> Hien tai project chua co `mvnw` (Maven Wrapper), nen neu khong co `mvn` thi uu tien Cach A.

## 6) Che do GUI va CLI cua client

- Mac dinh: `MainClient` mo GUI Swing
- Neu muon quay lai menu dong lenh (CLI), chay `MainClient` voi tham so:

```text
--cli
```

## 7) Chuc nang hien co

- Kiem tra ket noi server bang `PING`
- Xoa nhan vien theo ma (`DEL_NV|<ma_nv>`)
- Xoa phong ban theo ma (`DEL_PB|<ma_pb>`) khi phong khong con nhan vien
- Liet ke phong ban (`LIST_PB`)

## 8) Dinh dang giao thuc TCP

- Moi request/response la 1 dong text UTF-8 ket thuc boi `\n`
- Dinh dang tong quat:

```text
LENH|tham_so_1|tham_so_2|...
```

- Response:
  - `OK|...`
  - `ERR|...`

## 9) Loi thuong gap va cach xu ly

1. `Access denied for user...`
   - Kiem tra `db.user`, `db.password` trong `application.properties`.
2. `Unknown database 'ltm_btl'`
   - Chua chay `database/schema.sql`.
3. `Client khong ket noi duoc server`
   - Dam bao da chay `MainServer` truoc.
   - Kiem tra dung `host`, `port`.
4. `mvn is not recognized`
   - May chua cai Maven hoac chua add PATH.
   - Co the chay bang IDE khong can Maven CLI.

## 10) Mo rong de xuat

- Them form CRUD day du cho phong ban va nhan vien
- Them validate du lieu tren GUI
- Them test tu dong cho DAO va protocol
- Them `mvnw` de chay nhat quan tren moi may
