# Class Diagram — OOP Game Project

Tài liệu mô tả kiến trúc hướng đối tượng (UML Class Diagram) của **54 lớp/enum/interface/record đang hoạt động** (đã loại bỏ 3 lớp không được tham chiếu: `managers.ClassSession`, `objects.Library`, `inventory.view.ButtonView`).  
- **Sơ đồ tổng quan** (`1_overview.png`): giữ tên lớp và **1–3 thuộc tính / phương thức** tiêu biểu để bao quát kiến trúc trên 1 trang A4 dọc.
- **4 sơ đồ module chi tiết** (`2_screens_ui.png`–`5_inventory_shop.png`): hiển thị **đầy đủ toàn bộ thuộc tính và phương thức** (bao gồm constructor, getter/setter, helper) khớp 100% với mã nguồn Java hiện tại.

---

## Mục lục
1. [Sơ đồ tổng quan toàn hệ thống](#1-sơ-đồ-tổng-quan-toàn-hệ-thống)
2. [Module 1 — Screens, Launcher & UI Overlays](#2-module-1--screens-launcher--ui-overlays)
3. [Module 2 — Entities & World Objects](#3-module-2--entities--world-objects)
4. [Module 3 — Schedule, Grades & Time System](#4-module-3--schedule-grades--time-system)
5. [Module 4 — Inventory, Harvest Minigame & Shop](#5-module-4--inventory-harvest-minigame--shop)

## Ảnh PNG đã xuất (`docs/diagrams/`, tối ưu khổ giấy A4 dọc)
- [1_overview.png](diagrams/1_overview.png) — Sơ đồ tổng quan toàn hệ thống (`1260×1760 @2x`, tỷ lệ ~A4 dọc)
- [2_screens_ui.png](diagrams/2_screens_ui.png) — Module 1: Screens, Launcher & UI Overlays (`1580×2755 @2x`)
- [3_entities_objects.png](diagrams/3_entities_objects.png) — Module 2: Entities & World Objects (`1280×2292 @2x`)
- [4_schedule_grades.png](diagrams/4_schedule_grades.png) — Module 3: Schedule, Grades & Time System (`1280×1834 @2x`)
- [5_inventory_shop.png](diagrams/5_inventory_shop.png) — Module 4: Inventory, Harvest Minigame & Shop (`1580×2362 @2x`)

---

## 1. Sơ đồ tổng quan toàn hệ thống

```mermaid
%%{init: {"class": {"diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 24}, "flowchart": {"diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 24}}}%%
classDiagram
    direction LR

    class Game {
        <<LibGDX>>
    }
    class Screen {
        <<interface>>
    }
    class Disposable {
        <<interface>>
    }
    class Lwjgl3Launcher
    class StartupHelper
    class Main
    class LevelConfig
    class AudioManager {
        <<singleton>>
    }
    class TimeManager
    class OpeningScreen
    class LevelSelectScreen
    class GuideScreen
    class GameScreen
    class GameScreen_WorldSprite {
        <<record>>
    }
    class WinScreen
    class LoseScreen
    class HUD
    class GradeOverlayView
    class EndDayOverlayView
    class EndDayOverlayView_State {
        <<enumeration>>
    }
    class UiButton
    class Player
    class Guard
    class Guard_State {
        <<enumeration>>
    }
    class CharacterAnimator
    class PlayerAnimator
    class PlayerState {
        <<enumeration>>
    }
    class Direction4 {
        <<enumeration>>
    }
    class MapObjectSprite
    class MangoTree
    class Merchant
    class LuckyMan
    class ClassRoom
    class BuildingSprite
    class EndDayZone
    class ScheduleController
    class ScheduleManager
    class ScheduleManager_AttendanceListener {
        <<interface>>
    }
    class ScheduleManager_SubjectInfo
    class CourseSession
    class CourseSession_SessionEvent {
        <<enumeration>>
    }
    class Session
    class SubjectGrade
    class CourseGrade {
        <<enumeration>>
    }
    class ScheduleSetupView
    class ScheduleOverlayView
    class RoomSelectOverlayView
    class GameConfig {
        <<final>>
    }
    class AssetLoader {
        <<singleton>>
    }
    class Board
    class PlacedBlock
    class Blocks
    class BlocksManager
    class InventoryTemplate
    class InventoryTemplates {
        <<final>>
    }
    class ShopUpgrade
    class ShopUpgrade_Type {
        <<enumeration>>
    }
    class StudyMaterial
    class InventoryController
    class BoardView
    class TrayView
    class ShapeView
    class HarvestMinigameView
    class ShopView
    class ShopView_ShopTab {
        <<enumeration>>
    }

    Lwjgl3Launcher ..> StartupHelper
    Lwjgl3Launcher ..> Main
    Main --|> Game
    Main ..> AssetLoader
    Main ..> AudioManager
    Main ..> OpeningScreen

    OpeningScreen ..|> Screen
    LevelSelectScreen ..|> Screen
    GuideScreen ..|> Screen
    GameScreen ..|> Screen
    WinScreen ..|> Screen
    LoseScreen ..|> Screen

    OpeningScreen o-- Main
    LevelSelectScreen o-- Main
    GuideScreen o-- Main
    GameScreen o-- Main
    WinScreen o-- Main
    LoseScreen o-- Main

    OpeningScreen ..> LevelSelectScreen
    LevelSelectScreen ..> OpeningScreen
    LevelSelectScreen ..> GuideScreen
    LevelSelectScreen *-- "7" LevelConfig
    LevelSelectScreen *-- UiButton
    GuideScreen o-- LevelConfig
    GuideScreen ..> LevelSelectScreen
    GuideScreen ..> GameScreen
    GameScreen o-- LevelConfig
    GameScreen ..> WinScreen
    GameScreen ..> LoseScreen
    WinScreen ..> LevelSelectScreen
    LoseScreen ..> LevelSelectScreen

    GameScreen *-- Player
    GameScreen *-- Guard
    GameScreen *-- TimeManager
    GameScreen *-- HUD
    GameScreen *-- GradeOverlayView
    GameScreen *-- EndDayOverlayView
    GameScreen *-- RoomSelectOverlayView
    GameScreen *-- InventoryController
    GameScreen *-- ScheduleController
    GameScreen *-- "0..*" MangoTree
    GameScreen *-- Merchant
    GameScreen *-- LuckyMan
    GameScreen *-- EndDayZone
    GameScreen *-- "0..*" ClassRoom
    GameScreen *-- "0..*" BuildingSprite
    GameScreen ..> GameScreen_WorldSprite
    GameScreen ..|> ScheduleManager_AttendanceListener

    CharacterAnimator ..|> Disposable
    PlayerAnimator --|> CharacterAnimator
    Player *-- PlayerAnimator
    Player *-- "6" SubjectGrade
    Player o-- ScheduleManager
    Player --> PlayerState
    Player --> Direction4
    Guard *-- CharacterAnimator
    Guard --> Guard_State
    Guard --> Direction4
    Guard ..> Player

    MapObjectSprite ..|> Disposable
    MangoTree *-- MapObjectSprite
    Merchant *-- MapObjectSprite
    LuckyMan *-- MapObjectSprite

    EndDayOverlayView --> EndDayOverlayView_State
    EndDayOverlayView ..> Player
    EndDayOverlayView ..> ScheduleManager
    EndDayOverlayView ..> TimeManager
    GradeOverlayView ..> Player
    HUD ..> Player
    HUD ..> TimeManager

    ScheduleController *-- ScheduleManager
    ScheduleController *-- ScheduleSetupView
    ScheduleController *-- ScheduleOverlayView
    ScheduleController o-- "0..*" ClassRoom
    ScheduleManager *-- "0..*" CourseSession
    ScheduleManager *-- "6" ScheduleManager_SubjectInfo
    ScheduleManager o-- "0..*" ClassRoom
    CourseSession o-- ClassRoom
    CourseSession o-- "2" Session
    CourseSession --> CourseSession_SessionEvent
    SubjectGrade --> CourseGrade

    InventoryController o-- Player
    InventoryController *-- Board
    InventoryController *-- BlocksManager
    InventoryController *-- BoardView
    InventoryController *-- TrayView
    InventoryController *-- HarvestMinigameView
    InventoryController *-- ShopView
    InventoryController *-- "0..*" ShopUpgrade
    InventoryController *-- "0..*" StudyMaterial
    InventoryController o-- ShapeView
    InventoryController o-- PlacedBlock
    Board *-- "0..*" PlacedBlock
    Board o-- InventoryTemplate
    PlacedBlock o-- Blocks
    BlocksManager *-- "0..*" Blocks
    InventoryTemplate *-- "0..*" PlacedBlock
    InventoryTemplates ..> InventoryTemplate
    InventoryTemplates ..> GameConfig
    BoardView o-- Board
    BoardView ..> AssetLoader
    TrayView *-- "0..*" ShapeView
    ShapeView o-- Blocks
    ShapeView ..> AssetLoader
    HarvestMinigameView o-- Blocks
    ShopView --> ShopView_ShopTab
    ShopUpgrade --> ShopUpgrade_Type
```

---

## 2. Module 1 — Screens, Launcher & UI Overlays

```mermaid
%%{init: {"wrappingWidth": 600, "class": {"diagramPadding": 8, "nodeSpacing": 14, "rankSpacing": 28}, "flowchart": {"wrappingWidth": 600, "diagramPadding": 8, "nodeSpacing": 14, "rankSpacing": 28}}}%%
classDiagram
    direction LR

    class Game {
        <<LibGDX>>
        #screen Screen
        +setScreen(Screen) void
        +getScreen() Screen
        +render() void
        +resize(int, int) void
        +dispose() void
    }
    class Screen {
        <<interface>>
        +show() void
        +render(float delta) void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class Lwjgl3Launcher {
        +main(String[] args)$ void
        -createApplication()$ Lwjgl3Application
        -getDefaultConfiguration()$ Lwjgl3ApplicationConfiguration
    }
    class StartupHelper {
        -JVM_RESTARTED_ARG$ String
        -MAC_JRE_ERR_MSG$ String
        -LINUX_JRE_ERR_MSG$ String
        -CHILD_LOOP_ERR_MSG$ String
        -StartupHelper()
        +isLinuxNvidia()$ boolean
        +startNewJvmIfRequired()$ boolean
        +startNewJvmIfRequired(boolean inheritIO)$ boolean
        +startNewJvm0(boolean isMac, boolean inheritIO)$ boolean
        -getJreErrMsg(boolean isMac)$ String
        -getProcessID(boolean isMac)$ long
    }
    class Main {
        +V_WIDTH$ float
        +V_HEIGHT$ float
        +shapeRenderer ShapeRenderer
        +batch SpriteBatch
        +font BitmapFont
        +headingFont BitmapFont
        +titleFont BitmapFont
        +create() void
        -generateFont(FreeTypeFontGenerator, int) BitmapFont
        +dispose() void
    }
    class AudioManager {
        <<singleton>>
        -instance$ AudioManager
        -sfxVolume float
        -muted boolean
        -sfxMap Map~String, Sound~
        -AudioManager()
        +getInstance()$ AudioManager
        +registerSfx(String key, Sound sound) void
        +playSfx(String key) void
        +isMuted() boolean
        +setMuted(boolean muted) void
        +toggleMute() boolean
        +getSfxVolume() float
        +setSfxVolume(float sfxVolume) void
        +getEffectiveVolume() float
        +dispose() void
    }
    class LevelConfig {
        -levelNumber int
        -title String
        -targetGrade String
        -requiredAttendance int
        -requiredKnowledge int
        -requiredExperience int
        -maxSubjects int
        -durationDays int
        -unlocked boolean
        +LevelConfig(int, String, String, int, int, int, int, int, boolean)
        +createDefaultLevels()$ LevelConfig[]
        +getLevel1()$ LevelConfig
        +getLevelNumber() int
        +getTitle() String
        +getTargetGrade() String
        +getRequiredAttendance() int
        +getRequiredKnowledge() int
        +getRequiredExperience() int
        +getMaxSubjects() int
        +getDurationDays() int
        +isUnlocked() boolean
    }
    class OpeningScreen {
        -PARTICLE_COUNT$ int
        -SPEED_LINE_COUNT$ int
        -DUST_COUNT$ int
        -game Main
        -viewport FitViewport
        -openingBgTex Texture
        -particleTextures Texture[]
        -particleRegions TextureRegion[]
        -layout GlyphLayout
        -elapsed float
        -finished boolean
        -partX float[]
        -partY float[]
        -partSpeedY float[]
        -partRot float[]
        -partRotSpeed float[]
        -partSize float[]
        -partTexIdx int[]
        -lineX float[]
        -lineY float[]
        -lineLen float[]
        -lineSpeed float[]
        -dustX float[]
        -dustY float[]
        -dustLife float[]
        +OpeningScreen(Main game)
        -loadNearest(String path) Texture
        -resetDust(int i, float initialLife) void
        +show() void
        +render(float delta) void
        -updateEffects(float delta) void
        -drawFallingParticles() void
        -drawSpeedLinesAndDust() void
        -goToLevelSelect() void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class LevelSelectScreen {
        -UNLOCK_DELAY$ float
        -FALL_COUNT$ int
        -LEAF_VARIANTS$ int
        -MANGO_VARIANTS$ int
        -game Main
        -viewport FitViewport
        -levels LevelConfig[]
        -levelHitboxes Rectangle[]
        -bgTex Texture
        -volumeOnTex Texture
        -volumeOffTex Texture
        -dropTextures Texture[]
        -dropRegions TextureRegion[]
        -volumeButtonRect Rectangle
        -introButton UiButton
        -touchPos Vector2
        -layout GlyphLayout
        -screenTime float
        -noticeText String
        -noticeColor Color
        -noticeTimer float
        -disposed boolean
        -dropX float[]
        -dropY float[]
        -dropSpeed float[]
        -dropRot float[]
        -dropRotSpeed float[]
        -dropSize float[]
        -dropSpriteIdx int[]
        +LevelSelectScreen(Main game)
        -loadNearest(String path) Texture
        +show() void
        +render(float delta) void
        -handleInput() void
        -toggleAudio() void
        -showNotice(String text, Color color) void
        -updateDrops(float delta) void
        -drawFallingSprites() void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class GuideScreen {
        -game Main
        -levelConfig LevelConfig
        -viewport FitViewport
        -touchPos Vector2
        -step1Tex Texture
        -step2Tex Texture
        -step1BackRect Rectangle
        -step1NextRect Rectangle
        -step2BackRect Rectangle
        -step2StartRect Rectangle
        -currentStep int
        -disposed boolean
        +GuideScreen(Main game, LevelConfig levelConfig)
        +show() void
        +render(float delta) void
        -handleInput() void
        -goBackToLevelSelect() void
        -startLevel() void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class GameScreen {
        +V_WIDTH$ float
        +V_HEIGHT$ float
        -camera OrthographicCamera
        -viewport Viewport
        -uiViewport Viewport
        -player Player
        -timeManager TimeManager
        -merchant Merchant
        -luckyMan LuckyMan
        -endDayZone EndDayZone
        -guard Guard
        -HUD HUD
        -gradeOverlayView GradeOverlayView
        -endDayOverlayView EndDayOverlayView
        -roomSelectOverlayView RoomSelectOverlayView
        -inventoryController InventoryController
        -scheduleController ScheduleController
        -buildings List~BuildingSprite~
        +obstacles List~Rectangle~
        +polyObstacles List~Polygon~
        -mangoTrees List~MangoTree~
        +buildingList List~ClassRoom~
        -guardPath List~Vector2~
        -guardRange Rectangle
        -isInventoryOpen boolean
        -isGradeOpen boolean
        -activeBuildingForRooms ClassRoom
        -uiTouchPos Vector2
        -bannerMessage String
        -bannerColor Color
        -bannerTimer float
        -bannerLayout GlyphLayout
        -map TiledMap
        -mapRenderer OrthogonalTiledMapRenderer
        -hudViewport ScreenViewport
        -game Main
        -levelConfig LevelConfig
        -disposed boolean
        -alertPulseTime float
        +GameScreen(Main game)
        +GameScreen(Main game, LevelConfig levelConfig)
        -showBanner(String message, Color color) void
        +show() void
        +render(float delta) void
        -updateCamera() void
        -renderGuardAlert() void
        -renderWorldSpritesSorted() void
        -loadObjectsFromMap(TiledMap map) void
        -drawDebugGrid() void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class GameScreen_WorldSprite {
        <<record>>
        -y float
        -draw Runnable
        +y() float
        +draw() Runnable
    }
    class WinScreen {
        -LEAF_VARIANTS$ int
        -MANGO_VARIANTS$ int
        -CORNER_LEAVES$ float[][]
        -CORNER_MANGOS$ float[][]
        -game Main
        -viewport FitViewport
        -winBgTex Texture
        -leafTextures Texture[]
        -leafRegions TextureRegion[]
        -mangoTextures Texture[]
        -mangoRegions TextureRegion[]
        -layout GlyphLayout
        -elapsed float
        -finished boolean
        -disposed boolean
        +WinScreen(Main game)
        +WinScreen(Main, LevelConfig, int, int)
        -loadNearest(String path) Texture
        +show() void
        +render(float delta) void
        -returnToLevelSelect() void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class LoseScreen {
        -DURATION$ float
        -DROP_COUNT$ int
        -game Main
        -viewport FitViewport
        -loseBgTex Texture
        -layout GlyphLayout
        -elapsed float
        -finished boolean
        -dropX float[]
        -dropY float[]
        -dropSpeed float[]
        -dropLen float[]
        +LoseScreen(Main game)
        +show() void
        +render(float delta) void
        -updateDrops(float delta) void
        -returnToLevelSelect() void
        +resize(int width, int height) void
        +pause() void
        +resume() void
        +hide() void
        +dispose() void
    }
    class UiButton {
        -bounds Rectangle
        -text String
        -normalColor Color
        -hoverColor Color
        -borderColor Color
        -layout GlyphLayout
        +UiButton(float, float, float, float, String, Color, Color, Color)
        +contains(float x, float y) boolean
        +drawShape(ShapeRenderer, float, float, boolean) void
        +drawText(SpriteBatch, BitmapFont, boolean) void
        +setText(String text) void
        +getBounds() Rectangle
    }
    class HUD {
        -GOLD_ICON_PATH$ String
        -HEART_ICON_PATH$ String
        -GOLD_BOX_X$ float
        -GOLD_BOX_W$ float
        -GOLD_BOX_H$ float
        -GOLD_ICON_SIZE$ float
        -HEART_SIZE$ float
        -HEART_SPACING$ float
        -GOLD_BOX_BG$ Color
        -virtualWidth float
        -virtualHeight float
        -layout GlyphLayout
        -goldCoinTexture Texture
        -heartTexture Texture
        +HUD(float virtualWidth, float virtualHeight)
        -loadAssets() void
        +renderShapes(ShapeRenderer, Player) void
        +renderText(SpriteBatch, BitmapFont, Player, TimeManager) void
        +dispose() void
    }
    class GradeOverlayView {
        -HUST_RED$ Color
        -HUST_DARK_RED$ Color
        -BG_DARK$ Color
        -ROW_BG$ Color
        -BORDER_GRAY$ Color
        -toggleButton Rectangle
        -popupBounds Rectangle
        -closeButton Rectangle
        -layout GlyphLayout
        +GradeOverlayView(float worldWidth, float worldHeight)
        +isToggleClicked(float x, float y) boolean
        +isCloseClicked(float x, float y) boolean
        -getGradeColor(CourseGrade grade) Color
        +drawToggleButtonShape(ShapeRenderer, boolean) void
        +drawToggleButtonText(SpriteBatch, BitmapFont, boolean) void
        +drawPopupShapes(ShapeRenderer, Player) void
        +drawPopupBorders(ShapeRenderer, Player) void
        -getGpaColor(float gpa) Color
        +drawPopupText(SpriteBatch, BitmapFont, Player) void
    }
    class EndDayOverlayView {
        -HUST_RED$ Color
        -BG_DARK$ Color
        -ROW_BG$ Color
        -BORDER_GRAY$ Color
        -state EndDayOverlayView.State
        -lastMissedCount int
        -confirmBounds Rectangle
        -yesButton Rectangle
        -noButton Rectangle
        -summaryBounds Rectangle
        -touchPos Vector2
        -layout GlyphLayout
        +EndDayOverlayView(float worldWidth, float worldHeight)
        +isOpen() boolean
        +openConfirm() void
        +close() void
        +handleInput(Viewport, Player, ScheduleManager, TimeManager) void
        -confirmEndDay(Player, ScheduleManager, TimeManager) void
        +render(ShapeRenderer, SpriteBatch, BitmapFont, Viewport, Player, TimeManager) void
        -renderConfirm(ShapeRenderer, SpriteBatch, BitmapFont, Viewport) void
        -renderSummary(ShapeRenderer, SpriteBatch, BitmapFont, Viewport, Player, TimeManager) void
        -getGradeColor(CourseGrade grade) Color
        -drawCentered(SpriteBatch, BitmapFont, String, float, float, Color) void
    }
    class EndDayOverlayView_State {
        <<enumeration>>
        NONE
        CONFIRM
        SUMMARY
    }

    Lwjgl3Launcher ..> StartupHelper
    Lwjgl3Launcher ..> Main
    Main --|> Game
    Main ..> AudioManager

    OpeningScreen ..|> Screen
    LevelSelectScreen ..|> Screen
    GuideScreen ..|> Screen
    GameScreen ..|> Screen
    WinScreen ..|> Screen
    LoseScreen ..|> Screen

    OpeningScreen o-- Main
    LevelSelectScreen o-- Main
    LevelSelectScreen *-- "7" LevelConfig
    LevelSelectScreen *-- UiButton
    LevelSelectScreen ..> AudioManager
    GuideScreen o-- Main
    GuideScreen o-- LevelConfig
    GuideScreen ..> AudioManager
    GameScreen o-- Main
    GameScreen o-- LevelConfig
    GameScreen *-- HUD
    GameScreen *-- GradeOverlayView
    GameScreen *-- EndDayOverlayView
    GameScreen ..> GameScreen_WorldSprite
    WinScreen o-- Main
    WinScreen ..> LevelConfig
    LoseScreen o-- Main

    EndDayOverlayView *-- EndDayOverlayView_State
```

---

## 3. Module 2 — Entities & World Objects

```mermaid
%%{init: {"wrappingWidth": 600, "class": {"diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 22}, "flowchart": {"wrappingWidth": 600, "diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 22}}}%%
classDiagram
    direction TB

    class Disposable {
        <<interface>>
        +dispose() void
    }
    class CharacterAnimator {
        +FRAME_COUNT$ int
        -IDLE_FRAME_DURATION$ float
        -WALK_FRAME_DURATION$ float
        -RUN_FRAME_DURATION$ float
        -rootFolder String
        -loadedTextures Array~Texture~
        -baseAnimation Animation~TextureRegion~
        -idleAnimation Animation~TextureRegion~
        -walkAnimations Map~Direction4, Animation~TextureRegion~~
        -runAnimations Map~Direction4, Animation~TextureRegion~~
        -currentState PlayerState
        -currentDirection Direction4
        -stateTime float
        +CharacterAnimator(String rootFolder)
        -loadAnimations() void
        -loadDirectionalSequence(String, String, float) Animation~TextureRegion~
        -loadSingleFrame(String path) Animation~TextureRegion~
        -loadSequence(String, float, PlayMode) Animation~TextureRegion~
        +update(float, PlayerState, Direction4) void
        +getCurrentFrame() TextureRegion
        +isIdleFinished() boolean
        -resolveAnimation() Animation~TextureRegion~
        +hasLoadedFrames() boolean
        +dispose() void
    }
    class PlayerAnimator {
        +PlayerAnimator()
    }
    class Player {
        +position Vector2
        +width float
        +height float
        -WALK_SPEED float
        -RUN_SPEED float
        +maxStamina float
        +currentStamina float
        +currentCooldown float
        -STAMINA_DRAIN float
        -STAMINA_RECOVER float
        -COOLDOWN_RUNNING float
        +isRunning boolean
        +gold int
        +MAX_HEARTS$ int
        -hearts int
        +inventoryTemplateIndex int
        -IDLE_TRIGGER_DELAY$ float
        +hitbox Rectangle
        -mtv MinimumTranslationVector
        +state PlayerState
        +facingDirection Direction4
        -stationaryTimer float
        -animator PlayerAnimator
        -subjectGrades List~SubjectGrade~
        -scheduleManager ScheduleManager
        +Player(float startX, float startY)
        -initSubjectGrades() void
        +setScheduleManager(ScheduleManager) void
        +getGpa() float
        +getTotalCredits() int
        +getAcademicRank() String
        +getSubjectGrades() List~SubjectGrade~
        +getSubjectGrade(int subjectIndex) SubjectGrade
        +update(float, List~Rectangle~, List~Polygon~) void
        -handleMovement(float, List~Rectangle~, List~Polygon~) void
        -resolvePolygonCollisions(List~Polygon~) void
        -rectToPolygon(Rectangle r) Polygon
        +recoverStamina(float delta) void
        -handleStamina(float delta) void
        +getHearts() int
        +loseHeart() void
        +hasLostAllHearts() boolean
        +getInventoryTemplateIndex() int
        +setInventoryTemplateIndex(int index) void
        +render(SpriteBatch batch) void
        +render(ShapeRenderer shapeRenderer) void
        +dispose() void
    }
    class Guard {
        +position Vector2
        +hitbox Rectangle
        +width float
        +height float
        +currentSpeed float
        -speedWalk float
        -speedChase float
        -pointList List~Vector2~
        -currentTargetX Vector2
        -radiusDetect float
        +playerCatched boolean
        -detectRange Circle
        -timeChasing float
        -guardRange Rectangle
        -currentState Guard.State
        -facingDirection Direction4
        -animator CharacterAnimator
        +Guard(float, float, List~Vector2~, Rectangle)
        +update(float delta, Player player) void
        +update(float delta, Player player, boolean isHarvesting) void
        -handleWalkMovement(float delta) void
        -handleChaseMovement(float delta, Player player) void
        -catchPlayer(Player player) void
        +isPlayerDetected() boolean
        +render(SpriteBatch batch) void
        +renderBody(ShapeRenderer shapeRenderer) void
        +dispose() void
        +renderDebug(ShapeRenderer shapeRenderer) void
    }
    class Direction4 {
        <<enumeration>>
        UP
        RIGHT
        DOWN
        LEFT
        -key String
        ~Direction4(String key)
        +getKey() String
        +fromVector(float dx, float dy)$ Direction4
    }
    class PlayerState {
        <<enumeration>>
        BASE
        IDLE
        WALK
        RUN
    }
    class Guard_State {
        <<enumeration>>
        WALK
        CHASE
    }
    class MapObjectSprite {
        -DEFAULT_ANIM_FRAMES$ int
        -DEFAULT_FRAME_DURATION$ float
        -loadedTextures Array~Texture~
        -animation Animation~TextureRegion~
        -stateTime float
        +MapObjectSprite(String basePath)
        +MapObjectSprite(String basePath, float frameDuration)
        -load(String basePath, float frameDuration) void
        +update(float delta) void
        +render(SpriteBatch, float, float, float, float) void
        +hasTexture() boolean
        +dispose() void
    }
    class MangoTree {
        +positionX float
        +positionY float
        +height float
        +width float
        +spriteWidth float
        +spriteHeight float
        +spriteScale float
        ~interactArea Rectangle
        +stealProgress float
        +TIME_TO_STEAL float
        +isPlayerInRange boolean
        -sprite MapObjectSprite
        +MangoTree(float, float, float, float)
        +update(float delta, Player player) void
        +render(ShapeRenderer shapeRenderer) void
        +render(SpriteBatch batch) void
        +dispose() void
    }
    class Merchant {
        +positionX float
        +positionY float
        +width float
        +height float
        -interactArea Rectangle
        +isPlayerInRange boolean
        -sprite MapObjectSprite
        +Merchant(float, float, float, float)
        +update(float delta, Player player) void
        +render(ShapeRenderer shapeRenderer) void
        +render(SpriteBatch batch) void
        +dispose() void
    }
    class LuckyMan {
        -PANEL_X$ float
        -PANEL_Y$ float
        -PANEL_W$ float
        -PANEL_H$ float
        -ROLL_BOX_W$ float
        -ROLL_BOX_H$ float
        -ROLL_BOX_X$ float
        -ROLL_BOX_Y$ float
        -BET_STEP$ int
        -SCRIPTED_FIRST_10_ROLLS$ int[]
        -rollCount int
        +positionX float
        +positionY float
        +width float
        +height float
        -interactArea Rectangle
        +isPlayerInRange boolean
        -sprite MapObjectSprite
        -open boolean
        -betAmount int
        -lastRolledNumber Integer
        -resultText String
        -resultColor Color
        -decButton Rectangle
        -incButton Rectangle
        -pct25Button Rectangle
        -pct50Button Rectangle
        -pct100Button Rectangle
        -evenButton Rectangle
        -oddButton Rectangle
        -touchPos Vector3
        -layout GlyphLayout
        +LuckyMan(float, float, float, float)
        +update(float delta, Player player) void
        +open(Player player) void
        +close() void
        +isOpen() boolean
        +handleInput(Viewport uiViewport, Player player) void
        -adjustBet(int deltaAmount, Player player) void
        -setBetPercent(float ratio, Player player) void
        -rollEvenOdd(boolean choseEven, Player player) void
        -rollNumber() int
        +render(ShapeRenderer shapeRenderer) void
        +render(SpriteBatch batch) void
        +renderUI(ShapeRenderer, SpriteBatch, BitmapFont, Viewport, Player) void
        -drawButtonShape(ShapeRenderer, Rectangle, float, float, float) void
        -drawCenteredText(SpriteBatch, BitmapFont, String, float, float, Color) void
        +dispose() void
    }
    class ClassRoom {
        +nameRoom String
        +position Vector2
        +width float
        +height float
        +isPlayerInRange boolean
        +isAttended boolean
        +interactArea Rectangle
        +bounds Rectangle
        -promptMessage String
        +ClassRoom(String, float, float, float, float)
        +update(float delta, Player player) void
        +render(ShapeRenderer shapeRenderer) void
        +renderPrompt(SpriteBatch, BitmapFont, float) void
        +dispose() void
    }
    class EndDayZone {
        +interactArea Rectangle
        +isPlayerInRange boolean
        +EndDayZone(float x, float y, float width, float height)
        +update(float delta, Player player) void
        +render(ShapeRenderer shapeRenderer) void
        +renderPrompt(SpriteBatch, BitmapFont, float) void
    }
    class BuildingSprite {
        -region TextureRegion
        -x float
        -y float
        -width float
        -height float
        +BuildingSprite(TextureRegion, float, float, float, float)
        +getPositionY() float
        +getHeight() float
        +render(SpriteBatch batch) void
    }

    CharacterAnimator ..|> Disposable
    PlayerAnimator --|> CharacterAnimator
    CharacterAnimator --> PlayerState
    CharacterAnimator --> Direction4

    Player *-- PlayerAnimator
    Player --> PlayerState
    Player --> Direction4

    Guard *-- CharacterAnimator
    Guard *-- Guard_State
    Guard --> Direction4
    Guard ..> PlayerState
    Guard ..> Player

    MapObjectSprite ..|> Disposable
    MangoTree *-- MapObjectSprite
    MangoTree ..> Player
    Merchant *-- MapObjectSprite
    Merchant ..> Player
    LuckyMan *-- MapObjectSprite
    LuckyMan ..> Player
    ClassRoom ..> Player
    EndDayZone ..> Player
```

---

## 4. Module 3 — Schedule, Grades & Time System

```mermaid
%%{init: {"wrappingWidth": 600, "class": {"diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 22}, "flowchart": {"wrappingWidth": 600, "diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 22}}}%%
classDiagram
    direction TB

    class ScheduleController {
        +manager ScheduleManager
        -setupView ScheduleSetupView
        -overlayView ScheduleOverlayView
        -isOverlayOpen boolean
        -touchPos Vector2
        -draggingSubjectIdx int
        ~buildingList List~ClassRoom~
        +ScheduleController(float, float, List~ClassRoom~)
        +ScheduleController(float, float, List~ClassRoom~, int)
        +handleInput(Viewport viewport) void
        +render(ShapeRenderer, SpriteBatch, BitmapFont) void
        +isBlockingGameplay() boolean
        +getManager() ScheduleManager
    }
    class ScheduleSetupView {
        -HUST_RED$ Color
        -HUST_DARK_RED$ Color
        -BG_WHITE$ Color
        -SIDEBAR_BG$ Color
        -GRID_LINE$ Color
        -panelBounds Rectangle
        -sidebarBounds Rectangle
        -gridBounds Rectangle
        -paletteCards Array~Rectangle~
        -clearButton Rectangle
        -autoFillButton Rectangle
        -confirmButton Rectangle
        -timeColWidth float
        -headerHeight float
        -dayColWidth float
        -rowHeight float
        -statusLayout GlyphLayout
        +ScheduleSetupView(float worldWidth, float worldHeight)
        +getCardSubjectAt(float x, float y) int
        +getCourseRect(CourseSession cs) Rectangle
        +getRemoveBadgeRect(Rectangle courseRect) Rectangle
        +getGridCellAt(float x, float y) int[]
        +drawShapes(ShapeRenderer, ScheduleManager, int, float, float) void
        +drawBorders(ShapeRenderer, ScheduleManager, int, float, float) void
        +drawText(SpriteBatch, BitmapFont, ScheduleManager, int, float, float) void
        +isClearClicked(float x, float y) boolean
        +isAutoFillClicked(float x, float y) boolean
        +isConfirmClicked(float x, float y) boolean
    }
    class ScheduleOverlayView {
        -HUST_RED$ Color
        -HUST_DARK_RED$ Color
        -GRID_LINE$ Color
        -toggleButton Rectangle
        -popupBounds Rectangle
        -closeButton Rectangle
        -gridBounds Rectangle
        -timeColWidth float
        -headerHeight float
        -dayColWidth float
        -rowHeight float
        -layout GlyphLayout
        +ScheduleOverlayView(float worldWidth, float worldHeight)
        +drawToggleButtonShape(ShapeRenderer, boolean) void
        +drawToggleButtonText(SpriteBatch, BitmapFont, boolean) void
        +drawPopupShapes(ShapeRenderer, ScheduleManager) void
        +drawPopupBorders(ShapeRenderer) void
        +drawPopupText(SpriteBatch, BitmapFont, ScheduleManager) void
        +isToggleClicked(float x, float y) boolean
        +isCloseClicked(float x, float y) boolean
    }
    class RoomSelectOverlayView {
        -HUST_RED$ Color
        -HUST_DARK_RED$ Color
        -BG_WHITE$ Color
        -ROOM_IDLE$ Color
        -ROOM_ACTIVE$ Color
        -ROOM_ATTENDED$ Color
        -popupBounds Rectangle
        -closeButton Rectangle
        -roomButtons Rectangle[]
        -layout GlyphLayout
        +RoomSelectOverlayView(float worldWidth, float worldHeight)
        +getClickedRoom(float x, float y) int
        +isCloseClicked(float x, float y) boolean
        -findActiveSessionAt(ScheduleManager, ClassRoom, int, TimeManager) CourseSession
        +drawShapes(ShapeRenderer, ClassRoom, ScheduleManager, TimeManager) void
        +drawBorders(ShapeRenderer) void
        +drawText(SpriteBatch, BitmapFont, ClassRoom, ScheduleManager, TimeManager) void
    }
    class ScheduleManager {
        +SUBJECTS$ SubjectInfo[]
        +ROOM_NUMBERS$ int[]
        ~buildingList List~ClassRoom~
        -placedCourses Array~CourseSession~
        -maxSubjects int
        -isConfirmed boolean
        +ScheduleManager(List~ClassRoom~ buildingList)
        +ScheduleManager(List~ClassRoom~ buildingList, int maxSubjects)
        +update(float delta, TimeManager timeManager) void
        +update(float, TimeManager, Player, AttendanceListener) void
        +tryAttendRoom(ClassRoom, int, TimeManager, boolean[]) String
        +penalizeUnattendedCoursesForDay(int day, Player player) int
        +clearAll() void
        +canPlace(int subjectIdx, int day, int startPeriod) boolean
        +placeSubject(int subjectIdx, int day, int startPeriod) boolean
        +removeSubject(int subjectIdx) void
        +autoGenerateValidSchedule() void
        +getSubjectIndexByName(String name) int
        +isSubjectPlaced(int subjectIdx) boolean
        +validateSchedule() String
        +getMaxSubjects() int
        -randomLoc() ClassRoom
        -randomRoom() int
        +getSessions() Array~CourseSession~
        +isConfirmed() boolean
        +setConfirmed(boolean confirmed) void
    }
    class ScheduleManager_AttendanceListener {
        <<interface>>
        +onNotification(String message, Color color) void
    }
    class ScheduleManager_SubjectInfo {
        +name String
        +shortName String
        +duration int
        +credits int
        +badgeColor Color
        +SubjectInfo(String, String, int, int, Color)
    }
    class CourseSession {
        -dayTime int
        -sessionTime String
        -subjectName String
        -startSession Session
        -endSession Session
        +location ClassRoom
        +room int
        +isRunning boolean
        +isAttended boolean
        -startNotified boolean
        -missedProcessed boolean
        +CourseSession(int, String, String, int, int, ClassRoom, int)
        +getDay() int
        +getSessionTime() String
        +getSubjectName() String
        +getStartPeriod() Session
        +getEndPeriod() Session
        +getLocation() ClassRoom
        +getRoom() int
        +setPeriods(int startPeriod, int endPeriod) void
        +getRoomText() String
        +getPeriodText() String
        +isCurrentlyActive(TimeManager timeManager) boolean
        +isMissedProcessed() boolean
        +markMissedProcessed() void
        +updateAndCheckEvent(TimeManager timeManager) SessionEvent
    }
    class CourseSession_SessionEvent {
        <<enumeration>>
        NONE
        STARTED
        MISSED
    }
    class Session {
        +FIXED_SESSIONS$ Session[]
        +sessionId int
        +start float
        +end float
        +Session(int sessionId, float start, float end)
        -formatHour(float hourFloat)$ String
        +getTimeRangeText() String
    }
    class TimeManager {
        +currentDay int
        +currentHour float
        -DAY_END float
        -TIME_SPEED float
        +update(float delta) void
        +advanceToNextDay() void
        +getFormattedTime() String
    }
    class SubjectGrade {
        -subjectIndex int
        -subjectName String
        -shortName String
        -credits int
        -grade CourseGrade
        +SubjectGrade(int, String, String, int)
        +getSubjectIndex() int
        +getSubjectName() String
        +getShortName() String
        +getCredits() int
        +getGrade() CourseGrade
        +isMaxGrade() boolean
        +increaseGrade() boolean
        +decreaseGrade() boolean
    }
    class CourseGrade {
        <<enumeration>>
        D
        C
        C_PLUS
        B
        B_PLUS
        A
        -label String
        -gpaPoint float
        ~CourseGrade(String label, float gpaPoint)
        +getLabel() String
        +getGpaPoint() float
        +isMax() boolean
        +isMin() boolean
        +next() CourseGrade
        +previous() CourseGrade
    }

    ScheduleController *-- ScheduleManager
    ScheduleController *-- ScheduleSetupView
    ScheduleController *-- ScheduleOverlayView

    ScheduleManager *-- "0..*" CourseSession
    ScheduleManager *-- "6" ScheduleManager_SubjectInfo
    ScheduleManager ..> ScheduleManager_AttendanceListener
    ScheduleManager ..> TimeManager

    CourseSession o-- "2" Session
    CourseSession *-- CourseSession_SessionEvent
    CourseSession ..> TimeManager

    SubjectGrade *-- CourseGrade

    ScheduleSetupView ..> ScheduleManager
    ScheduleSetupView ..> CourseSession
    ScheduleSetupView ..> Session
    ScheduleOverlayView ..> ScheduleManager
    ScheduleOverlayView ..> CourseSession
    ScheduleOverlayView ..> Session
    RoomSelectOverlayView ..> ScheduleManager
    RoomSelectOverlayView ..> CourseSession
    RoomSelectOverlayView ..> TimeManager
```

---

## 5. Module 4 — Inventory, Harvest Minigame & Shop

```mermaid
%%{init: {"wrappingWidth": 600, "class": {"diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 22}, "flowchart": {"wrappingWidth": 600, "diagramPadding": 8, "nodeSpacing": 12, "rankSpacing": 22}}}%%
classDiagram
    direction TB

    class InventoryController {
        -camera OrthographicCamera
        -viewport Viewport
        -board Board
        -boardView BoardView
        -blocksManager BlocksManager
        -trayView TrayView
        -harvestMinigameView HarvestMinigameView
        -shopView ShopView
        -currentTemplateIndex int
        -showTray boolean
        -showBoard boolean
        -showShop boolean
        -hoveredBlock PlacedBlock
        -hoveredUpgrade ShopUpgrade
        -hoveredMaterial StudyMaterial
        -currentShopTab ShopView.ShopTab
        -shopUpgrades List~ShopUpgrade~
        -studyMaterials List~StudyMaterial~
        -notificationText String
        -notificationColor Color
        -notificationTimer float
        -selectedShapeView ShapeView
        -draggedPlacedBlock PlacedBlock
        -dragOffsetX float
        -dragOffsetY float
        -touchPos Vector3
        -mouseX float
        -mouseY float
        -isGameOver boolean
        -player Player
        +InventoryController()
        +InventoryController(Player player)
        +setPlayer(Player player) void
        -syncTemplateWithPlayer() void
        +openInventoryOnly() void
        +openHarvestMenu() void
        +openShopMenu() void
        -initStudyMaterials() void
        +buyStudyMaterial(StudyMaterial mat) boolean
        -initShopUpgrades() void
        +buyUpgrade(ShopUpgrade upg) boolean
        +close() void
        +clearInventory() void
        +isShowTray() boolean
        +isShowBoard() boolean
        +isShowShop() boolean
        +sellBlock(PlacedBlock pb) boolean
        +update(float delta) void
        +render(ShapeRenderer, SpriteBatch, BitmapFont) void
        -handleInput() void
        -cancelDrag() void
        -isDropOnShop(float, float, ShapeView) boolean
        -getHoverCol(ShapeView sv) int
        -getHoverRow(ShapeView sv) int
        -switchTemplate(int index) void
        -placeAtFirstFit(Blocks block) void
        -restartGame() void
        +resize(int width, int height) void
        +dispose() void
    }
    class BoardView {
        -boardLogic Board
        -emptyCellColor Color
        -gridBorderColor Color
        -highlightOk Color
        -highlightFail Color
        +BoardView(Board boardLogic)
        +draw(ShapeRenderer shapeRenderer) void
        +drawWithHighlight(ShapeRenderer, int, int, Blocks, boolean) void
        +drawPlacedBlocks(SpriteBatch batch) void
        +cellPixelX(int col) float
        +cellPixelY(int row) float
        +colToPixelX(int col) float
        +rowToPixelY(int topRow, int shapeRows) float
        +pixelToCol(float pixelX) int
        +pixelToRow(float pixelY, int shapeRows) int
    }
    class TrayView {
        -shapeViews List~ShapeView~
        -centerX float
        -centerY float
        -boxBgColor Color
        -boxBorderColor Color
        +TrayView()
        +TrayView(float centerX, float centerY)
        +updateTray(Blocks shapeLogic) void
        +clear() void
        +hasShape() boolean
        +drawBackground(ShapeRenderer shapeRenderer) void
        +drawShapes(SpriteBatch batch) void
        +getTouchedShape(float mouseX, float mouseY) ShapeView
    }
    class ShapeView {
        -shapeLogic Blocks
        -x float
        -y float
        -totalWidth float
        -totalHeight float
        +ShapeView(Blocks shapeLogic, float startX, float startY)
        +draw(SpriteBatch batch) void
        +setPosition(float newX, float newY) void
        +contains(float mouseX, float mouseY) boolean
        +getShapeLogic() Blocks
        +getX() float
        +getY() float
        +getTotalWidth() float
        +getTotalHeight() float
    }
    class HarvestMinigameView {
        +CENTER_X$ float
        +CENTER_Y$ float
        -BAR_X$ float
        -BAR_Y$ float
        -BAR_WIDTH$ float
        -BAR_HEIGHT$ float
        -PROGRESS_BAR_X$ float
        -PROGRESS_BAR_Y$ float
        -PROGRESS_BAR_WIDTH$ float
        -PROGRESS_BAR_HEIGHT$ float
        -GREEN_ZONE_HEIGHT$ float
        -CIRCLE_RADIUS$ float
        -BAR_ACCEL$ float
        -BAR_GRAVITY$ float
        -MAX_BAR_SPEED$ float
        -DEFAULT_HARVEST_FILL_SPEED$ float
        -PROGRESS_DECAY_SPEED$ float
        -active boolean
        -pendingBlock Blocks
        -greenZoneY float
        -greenZoneVelocity float
        -circleY float
        -circleVelocity float
        -directionTimer float
        -progress float
        -harvestFillSpeed float
        -frameColor Color
        -barBgColor Color
        -progressBgColor Color
        -greenZoneColor Color
        -progressFillColor Color
        +startRound(Blocks nextMango) void
        +clear() void
        +isActive() boolean
        +getPendingBlock() Blocks
        +getHarvestFillSpeed() float
        +setHarvestFillSpeed(float speed) void
        +addHarvestSpeedBonus(float bonus) void
        +update(float delta) boolean
        -randomizeCircleMotion() void
        +drawShapes(ShapeRenderer shapeRenderer) void
        +drawText(SpriteBatch batch, BitmapFont font) void
    }
    class ShopView {
        +PANEL_X$ float
        +PANEL_Y$ float
        +PANEL_WIDTH$ float
        +PANEL_HEIGHT$ float
        +TAB_Y$ float
        +TAB_WIDTH$ float
        +TAB_HEIGHT$ float
        +TAB_SELL_X$ float
        +TAB_UPGRADE_X$ float
        +TAB_3_X$ float
        +SHELF_AREA_X$ float
        +SHELF_AREA_Y$ float
        +SHELF_AREA_W$ float
        +SHELF_AREA_H$ float
        -SHELF_COLS$ int
        -SHELF_ROWS$ int
        -ITEM_SIZE$ float
        -boxBg Color
        -boxBorder Color
        -boxHighlight Color
        -tabActiveBg Color
        -tabInactiveBg Color
        -shelfWood Color
        -shelfShadow Color
        -itemTextures Map~String, Texture~
        -getItemTexture(String texturePath) Texture
        +dispose() void
        +isInsideShopPanel(float mouseX, float mouseY) boolean
        -getTabX(ShopTab tab) float
        +getTouchedTab(float mouseX, float mouseY) ShopTab
        -getSlotX(int col) float
        -getSlotY(int row) float
        -isPointInSlot(float, float, int) boolean
        +getUpgradeAt(float, float, List~ShopUpgrade~) ShopUpgrade
        +getMaterialAt(float, float, List~StudyMaterial~) StudyMaterial
        +drawTabsShapes(ShapeRenderer, ShopTab) void
        +drawTabsText(SpriteBatch, BitmapFont, ShopTab) void
        -drawTabLabel(SpriteBatch, BitmapFont, ShopTab, String, float, ShopTab) void
        -drawLeftPanelBox(ShapeRenderer, boolean) void
        +drawBackground(ShapeRenderer, boolean, PlacedBlock) void
        +drawUpgradeInfoBackground(ShapeRenderer, ShopUpgrade) void
        -drawShelfFrameAndPlanks(ShapeRenderer) void
        +drawMaterialsShapes(ShapeRenderer, List~StudyMaterial~, StudyMaterial) void
        +drawMaterialsText(SpriteBatch, BitmapFont, List, StudyMaterial, Player, String, float, Color) void
        +drawShelvesShapes(ShapeRenderer, List~ShopUpgrade~, ShopUpgrade) void
        +drawShelvesText(SpriteBatch, BitmapFont, List~ShopUpgrade~) void
        +drawTextAndAvatar(SpriteBatch, BitmapFont, PlacedBlock, int, String, float, Color) void
        +drawUpgradeInfoText(SpriteBatch, BitmapFont, ShopUpgrade, String, float, Color) void
        -drawNotification(SpriteBatch, BitmapFont, String, float, Color) void
    }
    class ShopView_ShopTab {
        <<enumeration>>
        SELL
        UPGRADE
        TAB3
    }
    class Board {
        -grid Color[][]
        -width int
        -height int
        -placedBlocks List~PlacedBlock~
        -currentTemplate InventoryTemplate
        +Board(int width, int height)
        +getGrid() Color[][]
        +getWidth() int
        +getHeight() int
        +getPlacedBlocks() List~PlacedBlock~
        -rebuildGrid() void
        +canPlace(Blocks block, int startRow, int startCol) boolean
        +placeBlock(Blocks block, int startRow, int startCol) boolean
        +placeBlock(Blocks, int, int, boolean isFixed) boolean
        +getBlockAt(int row, int col) PlacedBlock
        +removeBlock(PlacedBlock pb) void
        +deleteBlock(PlacedBlock pb) boolean
        +deleteBlockAt(int row, int col) boolean
        +loadTemplate(InventoryTemplate template) void
        +getCurrentTemplate() InventoryTemplate
        +clearPlayerBlocks() void
        +reset() void
    }
    class BlocksManager {
        -shapePool List~Blocks~
        -random Random
        -curBlock Blocks
        +initShapePool() void
        +createRandomBlock() Blocks
        +generateCurBlock() void
        +getCurBlock() Blocks
        +setCurBlock(Blocks curBlock) void
    }
    class PlacedBlock {
        -block Blocks
        -row int
        -col int
        -fixed boolean
        +PlacedBlock(Blocks block, int row, int col)
        +PlacedBlock(Blocks, int, int, boolean fixed)
        +getBlock() Blocks
        +getRow() int
        +setRow(int row) void
        +getCol() int
        +setCol(int col) void
        +isFixed() boolean
        +occupies(int r, int c) boolean
    }
    class Blocks {
        -blocks boolean[][]
        -color Color
        -textureName String
        -drawAsWholeShape boolean
        -rows int
        -cols int
        -rotation int
        -price int
        +Blocks(boolean[][], Color)
        +Blocks(boolean[][], Color, String)
        +Blocks(boolean[][], Color, String, boolean)
        +Blocks(boolean[][], Color, String, boolean, int)
        +Blocks(boolean[][], Color, String, boolean, int, int)
        +getShape() boolean[][]
        +getColor() Color
        +getRows() int
        +getCols() int
        +getTextureName() String
        +isDrawAsWholeShape() boolean
        +getRotation() int
        +getPrice() int
        +setPrice(int price) void
        +rotateClockwise() Blocks
    }
    class InventoryTemplate {
        -id String
        -name String
        -description String
        -fixedBlocks List~PlacedBlock~
        +InventoryTemplate(String, String, String, List~PlacedBlock~)
        +getId() String
        +getName() String
        +getDescription() String
        +getFixedBlocks() List~PlacedBlock~
    }
    class InventoryTemplates {
        <<final>>
        +FIXED_COLOR$ Color
        -ALL_TEMPLATES$ List~InventoryTemplate~
        -InventoryTemplates()
        +getAllTemplates()$ List~InventoryTemplate~
        +getTemplate(int index)$ InventoryTemplate
        +getTemplateCount()$ int
        -createDotBlock()$ Blocks
        -createLockedBorderBlocks(int, int, int, int)$ List~PlacedBlock~
        -createSmallTemplate()$ InventoryTemplate
        -createMediumTemplate()$ InventoryTemplate
        -createLargeTemplate()$ InventoryTemplate
    }
    class ShopUpgrade {
        -id String
        -name String
        -description String
        -price int
        -type ShopUpgrade.Type
        -color Color
        -staminaBonus float
        -templateIndex int
        -harvestSpeedBonus float
        -texturePath String
        -purchased boolean
        +createStaminaUpgrade(String, String, String, int, Color, float)$ ShopUpgrade
        +createInventoryUpgrade(String, String, String, int, Color, int)$ ShopUpgrade
        +createHarvestSpeedUpgrade(String, String, String, int, Color, float)$ ShopUpgrade
        -ShopUpgrade(String, String, String, int, Type, Color, float, int, float)
        +getId() String
        +getName() String
        +getDescription() String
        +getPrice() int
        +getType() Type
        +getColor() Color
        +getStaminaBonus() float
        +getTemplateIndex() int
        +getHarvestSpeedBonus() float
        +getTexturePath() String
        +isPurchased() boolean
        +setPurchased(boolean purchased) void
    }
    class ShopUpgrade_Type {
        <<enumeration>>
        STAMINA
        INVENTORY_LAYOUT
        HARVEST_SPEED
    }
    class StudyMaterial {
        -subjectIndex int
        -name String
        -price int
        -color Color
        -texturePath String
        +StudyMaterial(int, String, int, Color, String)
        +getSubjectIndex() int
        +getName() String
        +getPrice() int
        +getColor() Color
        +getTexturePath() String
    }
    class GameConfig {
        <<final>>
        +SCREEN_WIDTH$ float
        +SCREEN_HEIGHT$ float
        +BOARD_ROWS$ int
        +BOARD_COLS$ int
        +CELL_SIZE$ float
        +CELL_GAP$ float
        +BOARD_START_X$ float
        +BOARD_START_Y$ float
        +BUTTON_X$ float
        +BUTTON_Y$ float
        +BUTTON_WIDTH$ float
        +BUTTON_HEIGHT$ float
        +TRAY_CENTER_X$ float
        +TRAY_CENTER_Y$ float
        +TRAY_BOX_SIZE$ float
        -GameConfig()
    }
    class AssetLoader {
        <<singleton>>
        -instance$ AssetLoader
        -assetManager AssetManager
        -textureRegions Map~String, TextureRegion~
        -AssetLoader()
        +getInstance()$ AssetLoader
        -generateDefaultTextures() void
        -createColoredTextureRegion(int, int, int, int) TextureRegion
        -createColoredTextureRegion(int, int, int, int, int) TextureRegion
        +getTextureRegion(String name) TextureRegion
        +getTextureRegion(String name, int rotation) TextureRegion
        +loadTexture(String name, String filePath) void
        -registerRotatedTextures(String name, Pixmap base) void
        +rotatePixmapClockwise(Pixmap src, int degrees)$ Pixmap
        +loadTextureAtlas(String atlasPath) void
        +getAssetManager() AssetManager
        +dispose() void
    }

    InventoryController *-- Board
    InventoryController *-- BoardView
    InventoryController *-- BlocksManager
    InventoryController *-- TrayView
    InventoryController *-- HarvestMinigameView
    InventoryController *-- ShopView
    InventoryController *-- "0..*" ShopUpgrade
    InventoryController *-- "0..*" StudyMaterial
    InventoryController o-- PlacedBlock
    InventoryController o-- ShapeView
    InventoryController ..> InventoryTemplates
    InventoryController ..> GameConfig

    BoardView o-- Board
    BoardView ..> GameConfig
    BoardView ..> AssetLoader
    TrayView *-- "0..*" ShapeView
    TrayView ..> GameConfig
    ShapeView o-- Blocks
    ShapeView ..> GameConfig
    ShapeView ..> AssetLoader
    HarvestMinigameView o-- Blocks
    ShopView ..> ShopView_ShopTab
    ShopView ..> GameConfig
    ShopView ..> PlacedBlock
    ShopView ..> ShopUpgrade
    ShopView ..> StudyMaterial

    Board *-- "0..*" PlacedBlock
    Board o-- InventoryTemplate
    PlacedBlock o-- Blocks
    BlocksManager *-- "0..*" Blocks
    InventoryTemplate *-- "0..*" PlacedBlock
    InventoryTemplates ..> InventoryTemplate
    InventoryTemplates ..> GameConfig
    ShopUpgrade *-- ShopUpgrade_Type
```
