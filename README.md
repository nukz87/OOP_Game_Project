# Bài tập lớn OOP: Game Hái Xoài Bách Khoa

## 1. Giới thiệu
Đây là đồ án Bài tập lớn môn **Lập trình hướng đối tượng (OOP)** được xây dựng bằng ngôn ngữ **Java** và framework **LibGDX**.

Trò chơi lấy bối cảnh khuôn viên Đại học Bách khoa Hà Nội (HUST). Người chơi hóa thân thành một sinh viên vừa phải quản lý thời khóa biểu, đi học điểm danh, ôn bài tại thư viện để đảm bảo điểm số, vừa thực hiện thử thách hái xoài trong trường và né tránh sự truy đuổi của bảo vệ.

### Các tính năng chính:
* **Di chuyển & Tương tác bản đồ:** Khám phá khuôn viên trường (giảng đường, thư viện, cây xoài, cửa hàng) được thiết kế bằng Tiled Map.
* **Hệ thống Thời khóa biểu & Điểm danh:** Quản lý lịch học, điểm danh đúng giờ và tính điểm tổng kết cuối kỳ.
* **Hệ thống Túi đồ (Grid Inventory):** Minigame sắp xếp các vật phẩm (xoài, tài liệu học tập) theo dạng khối hình học vào balo.
* **AI Bảo vệ & Hệ thống Cửa hàng:** Bảo vệ tuần tra và truy đuổi khi phát hiện người chơi; hệ thống nâng cấp vật phẩm giúp tăng khả năng sinh tồn.

## 2. Công nghệ & Kiến trúc
* **Ngôn ngữ:** Java
* **Thư viện / Framework:** LibGDX (LWJGL3), Tiled Map Editor
* **Công cụ build:** Gradle
* **Thiết kế:** Áp dụng các tính chất của OOP (Đóng gói, Kế thừa, Đa hình, Trừu tượng) và mô hình **MVC (Model - View - Controller)** cho các phân hệ chính.

## Cấu trúc thư mục (Project Structure)

```text
OOP_Game_Project/
├── .vscode/
│   └── settings.json
├── assets/                                  # Tài nguyên đa phương tiện của trò chơi
│   ├── fonts/                               # Phông chữ (JetBrainsMono-Medium.ttf, arial.ttf)
│   ├── guard/                               # Sprite và animation nhân vật Bảo vệ (base, walk)
│   ├── images/                              # Hình ảnh các tòa nhà, thư viện
│   ├── map/                                 # Bản đồ Tiled (untitled.tmx) và các tileset (.tsx, .png)
│   ├── objects/                             # Vật thể trên bản đồ (mango_tree, materials, upgrades)
│   ├── player/                              # Sprite và animation nhân vật Sinh viên (idle, walk)
│   ├── screens/                             # Hình nền và hiệu ứng lá/xoài rơi cho các màn hình UI
│   ├── textures/shapes/                     # Khối hình học cho minigame sắp xếp túi đồ
│   └── ui/                                  # Biểu tượng giao diện (gold_coin.png, heart.png)
├── core/                                    # Module lõi chứa toàn bộ logic & giao diện game
│   ├── build.gradle
│   └── src/main/java/io/github/cuong/
│       ├── Main.java                        # Lớp điều phối chính (Game), quản lý batch, font, chuyển Screen
│       ├── entities/                        # Thực thể động trong thế giới game
│       │   ├── CharacterAnimator.java
│       │   ├── Direction4.java
│       │   ├── Guard.java
│       │   ├── Player.java
│       │   ├── PlayerAnimator.java
│       │   └── PlayerState.java
│       ├── inventory/                       # Hệ thống túi đồ, hái xoài & cửa hàng (MVC)
│       │   ├── asset/
│       │   │   └── AssetLoader.java
│       │   ├── config/
│       │   │   └── GameConfig.java
│       │   ├── controller/
│       │   │   └── InventoryController.java
│       │   ├── model/
│       │   │   ├── Blocks.java
│       │   │   ├── BlocksManager.java
│       │   │   ├── Board.java
│       │   │   ├── InventoryTemplate.java
│       │   │   ├── InventoryTemplates.java
│       │   │   ├── PlacedBlock.java
│       │   │   ├── ShopUpgrade.java
│       │   │   └── StudyMaterial.java
│       │   └── view/
│       │       ├── BoardView.java
│       │       ├── ButtonView.java
│       │       ├── HarvestMinigameView.java
│       │       ├── ShapeView.java
│       │       ├── ShopView.java
│       │       └── TrayView.java
│       ├── levels/                          # Cấu hình độ khó & tham số từng màn chơi
│       │   └── LevelConfig.java
│       ├── managers/                        # Các bộ quản lý trạng thái toàn cục
│       │   ├── AudioManager.java
│       │   ├── ClassSession.java
│       │   └── TimeManager.java
│       ├── objects/                         # Các công trình và NPC tương tác trên bản đồ
│       │   ├── BuildingSprite.java
│       │   ├── ClassRoom.java
│       │   ├── EndDayZone.java
│       │   ├── Library.java
│       │   ├── LuckyMan.java
│       │   ├── MangoTree.java
│       │   ├── MapObjectSprite.java
│       │   └── Merchant.java
│       ├── schedule/                        # Hệ thống Thời khóa biểu & Điểm danh (MVC)
│       │   ├── controller/
│       │   │   └── ScheduleController.java
│       │   ├── model/
│       │   │   ├── CourseGrade.java
│       │   │   ├── CourseSession.java
│       │   │   ├── ScheduleManager.java
│       │   │   ├── Session.java
│       │   │   └── SubjectGrade.java
│       │   └── view/
│       │       ├── RoomSelectOverlayView.java
│       │       ├── ScheduleOverlayView.java
│       │       └── ScheduleSetupView.java
│       ├── screens/                         # Các màn hình chính của trò chơi
│       │   ├── GameScreen.java
│       │   ├── GuideScreen.java
│       │   ├── LevelSelectScreen.java
│       │   ├── LoseScreen.java
│       │   ├── OpeningScreen.java
│       │   └── WinScreen.java
│       └── ui/                              # Các thành phần HUD & bảng phủ giao diện
│           ├── EndDayOverlayView.java
│           ├── GradeOverlayView.java
│           ├── HUD.java
│           └── UiButton.java
├── gradle/wrapper/                          # Gradle Wrapper đảm bảo đồng bộ phiên bản build
├── lwjgl3/                                  # Module khởi chạy ứng dụng trên nền tảng Desktop
│   ├── build.gradle
│   ├── nativeimage.gradle
│   ├── icons/
│   └── src/main/
│       ├── java/io/github/cuong/lwjgl3/
│       │   ├── Lwjgl3Launcher.java
│       │   └── StartupHelper.java
│       └── resources/
├── ASSETS_GUIDE.md
├── README.md
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
└── gradlew.bat
