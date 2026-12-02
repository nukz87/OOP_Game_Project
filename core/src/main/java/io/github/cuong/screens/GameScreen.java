package io.github.cuong.screens;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Intersector;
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
import io.github.cuong.entities.*;
import io.github.cuong.managers.*;
import io.github.cuong.objects.*;
import io.github.cuong.ui.*;
import io.github.cuong.schedule.model.*;
import io.github.cuong.inventory.controller.InventoryController;
import io.github.cuong.schedule.controller.ScheduleController;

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
    private Guard guard;
    private HUD HUD;
    // View nut [Y] BANG DIEM va popup bang diem hoc phan
    private GradeOverlayView gradeOverlayView;
    private InventoryController inventoryController;
    private ScheduleController scheduleController;
    private ClassSession classSession;
    private List<BuildingSprite> buildings;

    public List<Rectangle> obstacles;
    public List<Polygon> polyObstacles;
    private List<MangoTree> mangoTrees;
    public List<ClassRoom> buildingList;
    private record WorldSprite(float y, Runnable draw) {}

    private boolean isInventoryOpen = false;
    // Trang thai bat/tat popup Bang diem
    private boolean isGradeOpen = false;
    // Toa do chuot quy doi theo uiViewport de kiem tra click nut Bang diem
    private final Vector2 uiTouchPos = new Vector2();

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private ScreenViewport hudViewport = new ScreenViewport();

    private final Main game;

    public GameScreen(Main game) {
        this.game = game;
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

        player = new Player(V_WIDTH / 2f, V_HEIGHT / 2f);
        timeManager = new TimeManager();
        //mangoTree = new MangoTree(V_WIDTH / 2f, V_HEIGHT / 2f + 40, 30f, 30f);
        guard = new Guard(V_WIDTH / 2f - 200f, V_HEIGHT / 2f);
        //classRoom = new ClassRoom("D9-105", 1000, 1000, 1024, 256);
        //classSession = new ClassSession("Math", Session.FIXED_SESSIONS[0], Session.FIXED_SESSIONS[1], 1, classRoom, timeManager);
        
        obstacles = new ArrayList<>();
        polyObstacles = new ArrayList<>();
        //obstacles.add(classRoom.bounds);

        HUD = new HUD(V_WIDTH, V_HEIGHT);
        inventoryController = new InventoryController(player);

        TmxMapLoader.Parameters params = new TmxMapLoader.Parameters();
        params.textureMinFilter = Texture.TextureFilter.Nearest;
        params.textureMagFilter = Texture.TextureFilter.Nearest;

        map = new TmxMapLoader().load("map/untitled.tmx", params);
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        scheduleController = new ScheduleController(V_WIDTH, V_HEIGHT, buildingList);
        
        loadObjectsFromMap(map);
        // Khoi tao giao dien Bang diem theo kich thuoc man hinh ao 800x480
        gradeOverlayView = new GradeOverlayView(V_WIDTH, V_HEIGHT);
    }

    @Override
    public void render(float delta) {
        if (!isInventoryOpen) {
            // Xu ly mo/dong Bang diem bang phim Y, ESC hoac click chuot
            if (scheduleController.getManager().isConfirmed() && !scheduleController.isBlockingGameplay()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
                    isGradeOpen = !isGradeOpen;
                } else if (isGradeOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                    isGradeOpen = false;
                } else if (Gdx.input.justTouched()) {
                    uiTouchPos.set(Gdx.input.getX(), Gdx.input.getY());
                    uiViewport.unproject(uiTouchPos);
                    if (gradeOverlayView.isToggleClicked(uiTouchPos.x, uiTouchPos.y)) {
                        isGradeOpen = !isGradeOpen;
                    } else if (isGradeOpen && gradeOverlayView.isCloseClicked(uiTouchPos.x, uiTouchPos.y)) {
                        isGradeOpen = false;
                    }
                }
            }
            // Chi cho phep mo/xu ly TKB khi Bang diem dang dong
            if (!isGradeOpen) {
                scheduleController.handleInput(uiViewport);
            }
        }
        scheduleController.manager.update(delta, timeManager);
        boolean scheduleBlocking = scheduleController.isBlockingGameplay();
        // Tam dung gameplay khi dang mo TKB hoac Bang diem
        boolean gameplayBlocked = scheduleBlocking || isGradeOpen;

        boolean isPlayerInMangoRange = false;
        if (!gameplayBlocked) {
            for (MangoTree mangoTree : mangoTrees) {
                mangoTree.update(delta, player);
                if (mangoTree.isPlayerInRange) isPlayerInMangoRange = true;
            }
            merchant.update(delta, player);
            for (ClassRoom building : buildingList) {
                building.update(delta, player);
            }
            //classSession.update(delta);
            luckyMan.update(delta, player);

            if (luckyMan.isOpen()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)
                        || !luckyMan.isPlayerInRange) {
                    luckyMan.close();
                } else {
                    luckyMan.handleInput(uiViewport, player);
                }
            } else if (!isInventoryOpen) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                    if (isPlayerInMangoRange) {
                        isInventoryOpen = true;
                        inventoryController.openHarvestMenu();
                    } else if (merchant.isPlayerInRange) {
                        isInventoryOpen = true;
                        inventoryController.openShopMenu();
                    } else if (luckyMan.isPlayerInRange) {
                        luckyMan.open(player);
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

            if (!isInventoryOpen && !luckyMan.isOpen()) {
                player.update(delta, obstacles, polyObstacles);
            } else if (isInventoryOpen) {
                inventoryController.update(delta);
            }

            timeManager.update(delta);
            guard.update(delta, player);
            if (guard.playerCatched) {
                inventoryController.clearInventory();
                luckyMan.close();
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

        float lerp = 5.0f; // Tốc độ bám theo của camera
        camera.position.x += (player.position.x - camera.position.x) * lerp * delta;
        camera.position.y += (player.position.y - camera.position.y) * lerp * delta;
        camera.update();

        float pad = 64f;
        float viewWidth = camera.viewportWidth * camera.zoom + pad * 2;
        float viewHeight = camera.viewportHeight * camera.zoom + pad * 2;
        float viewX = camera.position.x - viewWidth / 2f;
        float viewY = camera.position.y - viewHeight / 2f;

        mapRenderer.setView(camera.combined, viewX, viewY, viewWidth, viewHeight);
        mapRenderer.render();

        //Gdx.gl.glClearColor(0.12f, 0.12f, 0.15f, 1f);
        //Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        //Bat mau alpha
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.setProjectionMatrix(camera.combined);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        //drawDebugGrid();
        guard.renderDebug(game.shapeRenderer);
        game.shapeRenderer.end();

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        player.render(game.shapeRenderer);
        for (MangoTree mangoTree : mangoTrees) {
            mangoTree.render(game.shapeRenderer);
        }
        //merchant.render(game.shapeRenderer);
        //luckyMan.render(game.shapeRenderer);
        guard.renderBody(game.shapeRenderer);
        for (ClassRoom building : buildingList) {
                building.render(game.shapeRenderer);
            }

        game.shapeRenderer.end();

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        renderWorldSpritesSorted();
        //classRoom.render(game.batch);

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
                game.font.draw(game.batch, "[E] Lucky Man (Ca cuoc)", V_WIDTH / 2f - 82f, 60f);
            } else {
                game.font.setColor(com.badlogic.gdx.graphics.Color.BLUE);
                for (ClassRoom building : buildingList) {
                    building.renderPrompt(game.batch, game.font, V_WIDTH);
                }
            }
        }
        game.batch.end();

        hudViewport.apply();
        game.batch.setProjectionMatrix(hudViewport.getCamera().combined);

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
        // An TKB khi Bang diem dang mo de tranh ve de len nhau
        if (!isGradeOpen) {
            scheduleController.render(game.shapeRenderer, game.batch, game.font);
        }

        // Ve nut [Y] BANG DIEM va popup Bang diem hoc phan khi da xac nhan TKB
        if (scheduleController.getManager().isConfirmed() && !scheduleBlocking) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            gradeOverlayView.drawToggleButtonShape(game.shapeRenderer, isGradeOpen);
            if (isGradeOpen) {
                gradeOverlayView.drawPopupShapes(game.shapeRenderer, player);
            }
            game.shapeRenderer.end();

            if (isGradeOpen) {
                game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                gradeOverlayView.drawPopupBorders(game.shapeRenderer, player);
                game.shapeRenderer.end();
            }

            game.batch.begin();
            gradeOverlayView.drawToggleButtonText(game.batch, game.font, isGradeOpen);
            if (isGradeOpen) {
                gradeOverlayView.drawPopupText(game.batch, game.font, player);
            }
            game.batch.end();
        }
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

        // Dark circular backdrop + red outer ring
        game.shapeRenderer.setColor(0.95f, 0.15f, 0.15f, 0.9f);
        game.shapeRenderer.circle(alertX, alertY, 42f * pulse, 32);
        game.shapeRenderer.setColor(0.12f, 0.06f, 0.06f, 0.92f);
        game.shapeRenderer.circle(alertX, alertY, 36f * pulse, 32);

        // Red exclamation mark (!)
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
            sprites.add(new WorldSprite(building.getPositionY() + building.getHeight(), () -> building.render(game.batch)));
        }

        sprites.add(new WorldSprite(merchant.positionY, () -> merchant.render(game.batch)));
        sprites.add(new WorldSprite(luckyMan.positionY, () -> luckyMan.render(game.batch)));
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
                    if ("buildingD3".equals(name)) {
                        buildingList.add(new ClassRoom("D3", x, y, 1056, 256));
                    }
                    if ("buildingD5".equals(name)) {
                        buildingList.add(new ClassRoom("D5", x, y, 831, 256));
                    }
                    if ("merchant".equals(name)) {
                        merchant = new Merchant(x, y, 104f, 96f);
                        
                    }
                    if ("lucky_man".equals(name)) {
                        luckyMan = new LuckyMan(x, y, 104f, 96f);
                    }
                }
                if (obj instanceof PolygonMapObject polyObj) {
                    Polygon poly = new Polygon(polyObj.getPolygon().getTransformedVertices());
                    polyObstacles.add(poly);
                }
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
        player.dispose();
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