package io.github.cuong.screens;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.objects.PolygonMapObject;

import io.github.cuong.Main;
import io.github.cuong.levels.LevelConfig;
import io.github.cuong.entities.Guard;
import io.github.cuong.entities.Player;
import io.github.cuong.inventory.controller.InventoryController;
import io.github.cuong.managers.TimeManager;
import io.github.cuong.objects.BuildingSprite;
import io.github.cuong.objects.ClassRoom;
import io.github.cuong.objects.EndDayZone;
import io.github.cuong.objects.LuckyMan;
import io.github.cuong.objects.MangoTree;
import io.github.cuong.objects.Merchant;
import io.github.cuong.schedule.controller.ScheduleController;
import io.github.cuong.schedule.view.RoomSelectOverlayView;
import io.github.cuong.ui.EndDayOverlayView;
import io.github.cuong.ui.GradeOverlayView;
import io.github.cuong.ui.HUD;

public class GameScreen implements Screen {
    public static final float V_WIDTH = 800f;
    public static final float V_HEIGHT = 480f;

    private OrthographicCamera camera;
    private Viewport viewport;
    private Viewport uiViewport;

    private Player player;
    private TimeManager timeManager;
    private Merchant merchant;
    private LuckyMan luckyMan;
    private EndDayZone endDayZone;
    private Guard guard;
    private HUD HUD;
    private GradeOverlayView gradeOverlayView;
    private EndDayOverlayView endDayOverlayView;
    private RoomSelectOverlayView roomSelectOverlayView;
    private InventoryController inventoryController;
    private ScheduleController scheduleController;

    private List<BuildingSprite> buildings;
    public List<Rectangle> obstacles;
    public List<Polygon> polyObstacles;
    private List<MangoTree> mangoTrees;
    public List<ClassRoom> buildingList;
    private List<Vector2> guardPath;
    private Rectangle guardRange;

    private record WorldSprite(float y, Runnable draw) {
    }

    private boolean isInventoryOpen = false;
    private boolean isGradeOpen = false;
    private ClassRoom activeBuildingForRooms = null;
    private final Vector2 uiTouchPos = new Vector2();

    private String bannerMessage = null;
    private Color bannerColor = Color.WHITE;
    private float bannerTimer = 0f;
    private final GlyphLayout bannerLayout = new GlyphLayout();

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ScreenViewport hudViewport = new ScreenViewport();

    private final Main game;
    private final LevelConfig levelConfig;
    private boolean disposed = false;

    public GameScreen(Main game) {
        this(game, LevelConfig.getLevel1());
    }

    public GameScreen(Main game, LevelConfig levelConfig) {
        this.game = game;
        this.levelConfig = levelConfig != null ? levelConfig : LevelConfig.getLevel1();
    }

    private void showBanner(String message, Color color) {
        this.bannerMessage = message;
        this.bannerColor = new Color(color);
        this.bannerTimer = 4.5f;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();

        viewport = new FitViewport(V_WIDTH, V_HEIGHT, camera);
        viewport.apply();

        uiViewport = new FitViewport(V_WIDTH, V_HEIGHT);
        uiViewport.apply(true);

        mangoTrees = new ArrayList<>();
        buildings = new ArrayList<>();
        buildingList = new ArrayList<>();
        guardPath = new ArrayList<>();

        player = new Player(V_WIDTH / 2f, V_HEIGHT / 2f);
        timeManager = new TimeManager();

        obstacles = new ArrayList<>();
        polyObstacles = new ArrayList<>();

        HUD = new HUD(V_WIDTH, V_HEIGHT);
        inventoryController = new InventoryController(player);

        TmxMapLoader.Parameters params = new TmxMapLoader.Parameters();
        params.textureMinFilter = Texture.TextureFilter.Nearest;
        params.textureMagFilter = Texture.TextureFilter.Nearest;

        map = new TmxMapLoader().load("map/untitled.tmx", params);
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        scheduleController = new ScheduleController(V_WIDTH, V_HEIGHT, buildingList, levelConfig.getMaxSubjects());
        player.setScheduleManager(scheduleController.getManager());

        loadObjectsFromMap(map);
        if (endDayZone == null) {
            endDayZone = new EndDayZone(16f, 64f, 140f, 140f);
        }

        if (!guardPath.isEmpty()) {
            Vector2 startPos = guardPath.get(0);
            guard = new Guard(startPos.x, startPos.y, guardPath, guardRange);
        } else {
            guard = new Guard(V_WIDTH / 2f - 200f, V_HEIGHT / 2f, guardPath, guardRange);
        }

        gradeOverlayView = new GradeOverlayView(V_WIDTH, V_HEIGHT);
        endDayOverlayView = new EndDayOverlayView(V_WIDTH, V_HEIGHT);
        roomSelectOverlayView = new RoomSelectOverlayView(V_WIDTH, V_HEIGHT);
    }

    @Override
    public void render(float delta) {
        if (bannerTimer > 0f) {
            bannerTimer -= delta;
            if (bannerTimer <= 0f) {
                bannerMessage = null;
            }
        }

        if (!isInventoryOpen && activeBuildingForRooms == null && !endDayOverlayView.isOpen()) {
            if (scheduleController.getManager().isConfirmed() && !scheduleController.isBlockingGameplay()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
                    isGradeOpen = !isGradeOpen;
                } else if (isGradeOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                    isGradeOpen = false;
                } else if (Gdx.input.justTouched()) {
                    uiTouchPos.set(Gdx.input.getX(), Gdx.input.getY());
                    uiViewport.unproject(uiTouchPos);
                    if (!isGradeOpen && gradeOverlayView.isToggleClicked(uiTouchPos.x, uiTouchPos.y)) {
                        isGradeOpen = true;
                    } else if (isGradeOpen && gradeOverlayView.isCloseClicked(uiTouchPos.x, uiTouchPos.y)) {
                        isGradeOpen = false;
                    }
                }
            }
            if (!isGradeOpen) {
                scheduleController.handleInput(uiViewport);
            }
        }

        boolean closedRoomThisFrame = false;
        if (activeBuildingForRooms != null) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.F)
                    || !activeBuildingForRooms.isPlayerInRange) {
                activeBuildingForRooms = null;
                closedRoomThisFrame = true;
            } else if (Gdx.input.justTouched()) {
                uiTouchPos.set(Gdx.input.getX(), Gdx.input.getY());
                uiViewport.unproject(uiTouchPos);
                if (roomSelectOverlayView.isCloseClicked(uiTouchPos.x, uiTouchPos.y)) {
                    activeBuildingForRooms = null;
                    closedRoomThisFrame = true;
                } else {
                    int chosenRoom = roomSelectOverlayView.getClickedRoom(uiTouchPos.x, uiTouchPos.y);
                    if (chosenRoom != -1) {
                        boolean[] ok = new boolean[1];
                        String msg = scheduleController.getManager().tryAttendRoom(
                                activeBuildingForRooms, chosenRoom, timeManager, ok);
                        showBanner(msg, ok[0] ? new Color(0.25f, 0.92f, 0.45f, 1f) : new Color(1f, 0.80f, 0.20f, 1f));
                        if (ok[0]) {
                            activeBuildingForRooms = null;
                            closedRoomThisFrame = true;
                        }
                    }
                }
            }
        }

        if (endDayOverlayView.isOpen()) {
            endDayOverlayView.handleInput(uiViewport, player, scheduleController.getManager(), timeManager);
        }

        scheduleController.manager.update(delta, timeManager, player, this::showBanner);
        if (!endDayOverlayView.isOpen()) {
            if (player.hasLostAllHearts()) {
                game.setScreen(new LoseScreen(game));
                dispose();
                return;
            }
            else if (timeManager.currentDay > 3) {
                game.setScreen(new WinScreen(game));
                dispose();
                return;
            }
        }
        
        boolean scheduleBlocking = scheduleController.isBlockingGameplay();
        boolean gameplayBlocked = scheduleBlocking || isGradeOpen || (activeBuildingForRooms != null) || endDayOverlayView.isOpen();

        boolean isPlayerInMangoRange = false;
        if (!gameplayBlocked) {
            for (MangoTree mangoTree : mangoTrees) {
                mangoTree.update(delta, player);
                if (mangoTree.isPlayerInRange)
                    isPlayerInMangoRange = true;
            }
            merchant.update(delta, player);
            for (ClassRoom building : buildingList) {
                building.update(delta, player);
            }
            luckyMan.update(delta, player);
            endDayZone.update(delta, player);

            if (luckyMan.isOpen()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)
                        || !luckyMan.isPlayerInRange) {
                    luckyMan.close();
                } else {
                    luckyMan.handleInput(uiViewport, player);
                }
            } else if (!isInventoryOpen) {
                if (!closedRoomThisFrame && Gdx.input.isKeyJustPressed(Input.Keys.F)) {
                    for (ClassRoom building : buildingList) {
                        if (building.isPlayerInRange) {
                            activeBuildingForRooms = building;
                            break;
                        }
                    }
                } else if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                    if (isPlayerInMangoRange) {
                        isInventoryOpen = true;
                        inventoryController.openHarvestMenu();
                    } else if (merchant.isPlayerInRange) {
                        isInventoryOpen = true;
                        inventoryController.openShopMenu();
                    } else if (luckyMan.isPlayerInRange) {
                        luckyMan.open(player);
                    } else if (endDayZone.isPlayerInRange) {
                        endDayOverlayView.openConfirm();
                    } else {
                        isInventoryOpen = true;
                        inventoryController.openInventoryOnly();
                    }
                }
            } else {
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                    isInventoryOpen = false;
                    inventoryController.close();
                }
            }

            if (!isInventoryOpen && !luckyMan.isOpen() && activeBuildingForRooms == null && !endDayOverlayView.isOpen()) {
                player.update(delta, obstacles, polyObstacles);
            } else if (isInventoryOpen) {
                inventoryController.update(delta);
            }

            timeManager.update(delta);
            boolean isHarvesting = isInventoryOpen && inventoryController.isShowTray();
            guard.update(delta, player, isHarvesting);
            if (guard.playerCatched) {
                inventoryController.clearInventory();
                luckyMan.close();
                activeBuildingForRooms = null;
                if (isInventoryOpen) {
                    isInventoryOpen = false;
                    inventoryController.close();
                }
            }

            if (isInventoryOpen && inventoryController.isShowTray() && !isPlayerInMangoRange) {
                isInventoryOpen = false;
                inventoryController.close();
            }
            if (isInventoryOpen && inventoryController.isShowShop() && !merchant.isPlayerInRange) {
                isInventoryOpen = false;
                inventoryController.close();
            }
        }

        ScreenUtils.clear(0, 0, 0, 1);

        float lerp = 5.0f;
        camera.position.x += (player.position.x - camera.position.x) * lerp * delta;
        camera.position.y += (player.position.y - camera.position.y) * lerp * delta;
        updateCamera();

        float pad = 64f;
        float viewWidth = camera.viewportWidth * camera.zoom + pad * 2;
        float viewHeight = camera.viewportHeight * camera.zoom + pad * 2;
        float viewX = camera.position.x - viewWidth / 2f;
        float viewY = camera.position.y - viewHeight / 2f;

        mapRenderer.setView(camera.combined, viewX, viewY, viewWidth, viewHeight);
        mapRenderer.render();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.setProjectionMatrix(camera.combined);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        guard.renderDebug(game.shapeRenderer);
        game.shapeRenderer.end();

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        player.render(game.shapeRenderer);
        for (MangoTree mangoTree : mangoTrees) {
            mangoTree.render(game.shapeRenderer);
        }
        guard.renderBody(game.shapeRenderer);
        for (ClassRoom building : buildingList) {
            building.render(game.shapeRenderer);
        }
        endDayZone.render(game.shapeRenderer);

        game.shapeRenderer.end();

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        renderWorldSpritesSorted();
        game.batch.end();

        if (isInventoryOpen) {
            inventoryController.render(game.shapeRenderer, game.batch, game.font);
        } else if (luckyMan.isOpen()) {
            luckyMan.renderUI(game.shapeRenderer, game.batch, game.font, uiViewport, player);
        }

        game.batch.getProjectionMatrix().setToOrtho2D(0, 0, V_WIDTH, V_HEIGHT);
        game.batch.begin();
        if (!isInventoryOpen && !luckyMan.isOpen() && !gameplayBlocked) {
            if (isPlayerInMangoRange) {
                game.font.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
                game.font.draw(game.batch, "[E] Hai xoai", V_WIDTH / 2f - 45f, 60f);
            } else if (merchant.isPlayerInRange) {
                game.font.setColor(com.badlogic.gdx.graphics.Color.GOLD);
                game.font.draw(game.batch, "[E] Cua hang (Ban do)", V_WIDTH / 2f - 80f, 60f);
            } else if (luckyMan.isPlayerInRange) {
                game.font.setColor(com.badlogic.gdx.graphics.Color.MAGENTA);
                game.font.draw(game.batch, "[E] Lucky Man (Thử vận may)", V_WIDTH / 2f - 95f, 60f);
            } else if (endDayZone.isPlayerInRange) {
                endDayZone.renderPrompt(game.batch, game.font, V_WIDTH);
            } else {
                game.font.setColor(com.badlogic.gdx.graphics.Color.BLUE);
                for (ClassRoom building : buildingList) {
                    building.renderPrompt(game.batch, game.font, V_WIDTH);
                }
            }
        }
        game.batch.end();

        uiViewport.apply();
        game.shapeRenderer.setProjectionMatrix(uiViewport.getCamera().combined);
        game.batch.setProjectionMatrix(uiViewport.getCamera().combined);

        HUD.renderShapes(game.shapeRenderer, player);
        HUD.renderText(game.batch, game.font, player, timeManager);

        if (guard.isPlayerDetected() && !scheduleBlocking) {
            alertPulseTime += delta;
            renderGuardAlert();
        } else {
            alertPulseTime = 0f;
        }

        uiViewport.apply();
        game.shapeRenderer.setProjectionMatrix(uiViewport.getCamera().combined);
        game.batch.setProjectionMatrix(uiViewport.getCamera().combined);

        if (!isGradeOpen && activeBuildingForRooms == null) {
            scheduleController.render(game.shapeRenderer, game.batch, game.font);
        }

        if (scheduleController.getManager().isConfirmed() && !scheduleBlocking && activeBuildingForRooms == null) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            if (!isGradeOpen) {
                gradeOverlayView.drawToggleButtonShape(game.shapeRenderer, false);
            } else {
                gradeOverlayView.drawPopupShapes(game.shapeRenderer, player);
            }
            game.shapeRenderer.end();

            if (isGradeOpen) {
                game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                gradeOverlayView.drawPopupBorders(game.shapeRenderer, player);
                game.shapeRenderer.end();
            }

            game.batch.begin();
            if (!isGradeOpen) {
                gradeOverlayView.drawToggleButtonText(game.batch, game.font, false);
            } else {
                gradeOverlayView.drawPopupText(game.batch, game.font, player);
            }
            game.batch.end();
        }

        if (activeBuildingForRooms != null) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            roomSelectOverlayView.drawShapes(game.shapeRenderer, activeBuildingForRooms,
                    scheduleController.getManager(), timeManager);
            game.shapeRenderer.end();

            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            roomSelectOverlayView.drawBorders(game.shapeRenderer);
            game.shapeRenderer.end();

            game.batch.begin();
            roomSelectOverlayView.drawText(game.batch, game.font, activeBuildingForRooms,
                    scheduleController.getManager(), timeManager);
            game.batch.end();
        }

        if (endDayOverlayView.isOpen()) {
            endDayOverlayView.render(game.shapeRenderer, game.batch, game.font, uiViewport, player, timeManager);
        }

        if (bannerMessage != null) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            game.font.setColor(Color.WHITE);
            bannerLayout.setText(game.font, bannerMessage);
            float bw = bannerLayout.width + 32f;
            float bh = 34f;
            float bx = (V_WIDTH - bw) / 2f;
            float by = V_HEIGHT - 86f;

            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            game.shapeRenderer.setColor(bannerColor);
            game.shapeRenderer.rect(bx - 2f, by - 2f, bw + 4f, bh + 4f);
            game.shapeRenderer.setColor(0.05f, 0.06f, 0.09f, 0.97f);
            game.shapeRenderer.rect(bx, by, bw, bh);
            game.shapeRenderer.end();

            game.batch.begin();
            game.font.draw(game.batch, bannerLayout, bx + 16f, by + (bh + bannerLayout.height) / 2f);
            game.batch.end();
        }
    }

    private void updateCamera() {
        int mapCols = map.getProperties().get("width", Integer.class);
        int mapRows = map.getProperties().get("height", Integer.class);
        int tileW = map.getProperties().get("tilewidth", Integer.class);
        int tileH = map.getProperties().get("tileheight", Integer.class);
        float worldW = mapCols * tileW;
        float worldH = mapRows * tileH;

        float halfViewW = (camera.viewportWidth * camera.zoom) / 2f;
        float halfViewH = (camera.viewportHeight * camera.zoom) / 2f;

        float camX = (worldW > halfViewW * 2f)
                ? MathUtils.clamp(player.position.x, halfViewW, worldW - halfViewW)
                : worldW / 2f;

        float camY = (worldH > halfViewH * 2f)
                ? MathUtils.clamp(player.position.y, halfViewH, worldH - halfViewH)
                : worldH / 2f;

        camera.position.set(camX, camY, 0f);
        camera.update();
    }

    private float alertPulseTime = 0f;

    private void renderGuardAlert() {
        float alertX = hudViewport.getWorldWidth() - 100f;
        float alertY = hudViewport.getWorldHeight() / 2f;
        float pulse = 1f + 0.08f * com.badlogic.gdx.math.MathUtils.sin(alertPulseTime * 8f);

        com.badlogic.gdx.Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
        com.badlogic.gdx.Gdx.gl.glBlendFunc(com.badlogic.gdx.graphics.GL20.GL_SRC_ALPHA,
                com.badlogic.gdx.graphics.GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.setProjectionMatrix(hudViewport.getCamera().combined);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        game.shapeRenderer.setColor(0.95f, 0.15f, 0.15f, 0.9f);
        game.shapeRenderer.circle(alertX, alertY, 42f * pulse, 32);
        game.shapeRenderer.setColor(0.12f, 0.06f, 0.06f, 0.92f);
        game.shapeRenderer.circle(alertX, alertY, 36f * pulse, 32);

        game.shapeRenderer.setColor(com.badlogic.gdx.graphics.Color.RED);
        game.shapeRenderer.rect(alertX - 6f * pulse, alertY - 5f * pulse, 12f * pulse, 32f * pulse);
        game.shapeRenderer.circle(alertX, alertY - 19f * pulse, 7f * pulse, 20);

        game.shapeRenderer.end();
    }

    private void renderWorldSpritesSorted() {
        List<WorldSprite> sprites = new ArrayList<>();

        for (MangoTree tree : mangoTrees) {
            sprites.add(new WorldSprite(tree.positionY, () -> tree.render(game.batch)));
        }
        for (BuildingSprite building : buildings) {
            sprites.add(
                    new WorldSprite(building.getPositionY() + building.getHeight(), () -> building.render(game.batch)));
        }

        sprites.add(new WorldSprite(merchant.positionY, () -> merchant.render(game.batch)));
        sprites.add(new WorldSprite(luckyMan.positionY, () -> luckyMan.render(game.batch)));
        sprites.add(new WorldSprite(guard.position.y, () -> guard.render(game.batch)));
        sprites.add(new WorldSprite(player.position.y, () -> player.render(game.batch)));

        sprites.sort((a, b) -> Float.compare(b.y(), a.y()));

        for (WorldSprite sprite : sprites) {
            sprite.draw().run();
        }
    }

    private void loadObjectsFromMap(TiledMap map) {
        MapLayer collisionLayer = map.getLayers().get("Collisions");
        if (collisionLayer != null) {
            for (MapObject obj : collisionLayer.getObjects()) {
                if (obj instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) obj).getRectangle();
                    obstacles.add(new Rectangle(rect));
                    String name = obj.getName();
                    float x = obj.getProperties().get("x", Float.class);
                    float y = obj.getProperties().get("y", Float.class);
                    float h = rect.height;
                    float w = rect.width;
                    if ("buildingD3".equals(name)) {
                        buildingList.add(new ClassRoom("D3", x, y, w, h));
                    }
                    if ("buildingD5".equals(name)) {
                        buildingList.add(new ClassRoom("D5", x, y, w, h));
                    }
                    if ("merchant".equals(name)) {
                        merchant = new Merchant(x, y, w, h);
                    }
                    if ("lucky_man".equals(name)) {
                        luckyMan = new LuckyMan(x, y, w, h);
                    }
                }
                if (obj instanceof PolygonMapObject polyObj) {
                    Polygon poly = new Polygon(polyObj.getPolygon().getTransformedVertices());
                    polyObstacles.add(poly);
                }
            }
        }

        MapLayer buildingLayer = map.getLayers().get("Buildings");
        if (buildingLayer != null) {
            for (MapObject obj : buildingLayer.getObjects()) {
                if (obj instanceof TiledMapTileMapObject tileObj) {
                    TextureRegion region = tileObj.getTile().getTextureRegion();
                    float x = tileObj.getX();
                    float y = tileObj.getY();
                    float width = region.getRegionWidth() * tileObj.getScaleX();
                    float height = region.getRegionHeight() * tileObj.getScaleY();

                    buildings.add(new BuildingSprite(region, x, y, width, height));
                }
            }
        }

        MapLayer guardLayer = map.getLayers().get("GuardPath");
        if (guardLayer != null) {
            List<MapObject> points = new ArrayList<>();
            for (MapObject obj : guardLayer.getObjects()) {
                if (obj.getName() != null && obj.getName().startsWith("guard_")) {
                    points.add(obj);
                }
                if (obj.getName() != null && "guard1_range".equals(obj.getName())
                        && obj instanceof RectangleMapObject) {
                    guardRange = ((RectangleMapObject) obj).getRectangle();
                }
            }
            points.sort(Comparator.comparing(MapObject::getName));
            for (MapObject obj : points) {
                float x = obj.getProperties().get("x", Float.class);
                float y = obj.getProperties().get("y", Float.class);
                guardPath.add(new Vector2(x, y));
            }
        }

        MapLayer spawnLayer = map.getLayers().get("Spawns");
        if (spawnLayer != null) {
            for (MapObject obj : spawnLayer.getObjects()) {
                String name = obj.getName();
                float x = obj.getProperties().get("x", Float.class);
                float y = obj.getProperties().get("y", Float.class);

                if ("player_spawn".equals(name)) {
                    player.position.set(x, y);
                }
                if ("mango_tree".equals(name)) {
                    mangoTrees.add(new MangoTree(x, y, 30f, 30f));
                }
                if ("guard".equals(name)) {
                    guard = new Guard(x, y, guardPath, guardRange);
                }
                if ("end_day".equals(name)) {
                    endDayZone = new EndDayZone(x, y, 80f, 80f);
                }
            }
        }
    }

    private void drawDebugGrid() {
        game.shapeRenderer.setColor(0.2f, 0.2f, 0.25f, 1f);
        int gridSize = 64;
        int worldMin = -1000;
        int worldMax = 2000;

        for (int x = worldMin; x <= worldMax; x += gridSize) {
            game.shapeRenderer.line(x, worldMin, x, worldMax);
        }
        for (int y = worldMin; y <= worldMax; y += gridSize) {
            game.shapeRenderer.line(worldMin, y, worldMax, y);
        }
    }

    @Override
    public void resize(int width, int height) {
        hudViewport.update(width, height, true);
        viewport.update(width, height);
        if (uiViewport != null) {
            uiViewport.update(width, height, true);
        }
        if (inventoryController != null) {
            inventoryController.resize(width, height);
        }
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        player.dispose();
        guard.dispose();
        for (MangoTree mangoTree : mangoTrees) {
            mangoTree.dispose();
        }
        merchant.dispose();
        luckyMan.dispose();
        map.dispose();
        mapRenderer.dispose();
        for (ClassRoom building : buildingList) {
            building.dispose();
        }
    }
}