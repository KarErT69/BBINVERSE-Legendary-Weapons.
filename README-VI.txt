BBINVERSE LEGENDARY WEAPONS - SOURCE v1.1.0 - NO RESOURCE PACK SKILLS
================================================

YÊU CẦU
- Paper Minecraft 26.2
- Java/JDK 25
- Maven 3.9+
- Plugin độc lập, không yêu cầu MythicMobs/ExecutableItems/Skript.

BIÊN DỊCH
1. Giải nén thư mục dự án.
2. Mở terminal tại thư mục có pom.xml.
3. Chạy: mvn clean package
4. File jar được tạo tại: target/legendary-weapons-1.0.0.jar

CÀI ĐẶT
1. Sao lưu server.
2. Dừng server.
3. Chép legendary-weapons-1.0.0.jar vào plugins/
4. Khởi động server.
5. Chỉnh plugins/BBINVERSELegendaryWeapons/config.yml và weapons.yml.
6. Dùng /bwinv help.

LỆNH
/bwinv weapons
/bwinv give <player> <id>
/bwinv awaken
/bwinv transform
/bwinv ultimate
/bwinv mastery
/bwinv reload

CÁCH DÙNG
- Cầm vũ khí ở tay chính.
- Chuột phải: dùng kỹ năng đang chọn.
- Shift + chuột phải: chuyển kỹ năng 1-4.
- /bwinv awaken: thức tỉnh khi mastery đạt ngưỡng.
- /bwinv transform: bật trạng thái biến hình.
- /bwinv ultimate: dùng Ultimate khi mastery đạt ngưỡng.

ID 20 VŨ KHÍ
ice_staff, flame_sword, thunder_blades, ocean_trident, divine_sword,
holy_blade, sun_moon_bow, immortal_spear, death_scythe, blood_moon,
void_staff, black_dragon, shadow_daggers, world_destroyer, sky_dragon,
time_staff, soul_sword, divine_cannon, dual_god_axes, genesis_blade.

LƯU Ý QUAN TRỌNG
- Đây là bản mã nguồn nền v1.0.0, chưa phải bản phát hành đã được kiểm thử
  trên máy chủ của bạn. Cần biên dịch bằng JDK 25 và chạy thử trên bản sao
  server trước khi đưa vào server chính.
- Kỹ năng sử dụng Particle, Sound, vùng sát thương và hiệu ứng trạng thái do Paper xử lý; không cần RSP.
  Mỗi vũ khí có tên riêng cho 4 kỹ năng. Hình dáng item vẫn dùng vật liệu Minecraft mặc định.
- Cơ chế item model riêng cho Java/Bedrock cần resource pack tương thích
  hai nền tảng. Geyser không tự chuyển đổi mọi custom model Java thành model PE.
- Boss được nhận diện bằng scoreboard tag: bwinv_boss.
- PvP damage multiplier mặc định 0.65; có thể chỉnh trong config.yml.
- Không dùng /reload của Minecraft để nạp plugin; dùng /bwinv reload cho config.
