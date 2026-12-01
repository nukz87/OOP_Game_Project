package io.github.cuong.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;

import io.github.cuong.Main;
import io.github.cuong.entities.Player;
import io.github.cuong.entities.Guard;
import io.github.cuong.managers.TimeManager;
import io.github.cuong.objects.LuckyMan;
import io.github.cuong.objects.MangoTree;
import io.github.cuong.objects.Merchant;
import io.github.cuong.ui.GradeOverlayView;
import io.github.cuong.ui.HUD;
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
    private MangoTree mangoTree;
    private Merchant merchant;
    private LuckyMan luckyMan;
    private Guard guard;
    private HUD HUD;
    // View nut [Y] BANG DIEM va popup bang diem hoc phan
    private GradeOverlayView gradeOverlayView;
    private InventoryController inventoryController;
    private ScheduleController scheduleController;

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

        

        player = new Player(V_WIDTH / 2f, V_HEIGHT / 2f);
        timeManager = new TimeManager();
        mangoTree = new MangoTree(V_WIDTH / 2f, V_HEIGHT / 2f + 40, 30f, 30f);
        merchant = new Merchant(V_WIDTH / 2f + 85f, V_HEIGHT / 2f + 40f, 30f, 30f);
        luckyMan = new LuckyMan(V_WIDTH / 2f - 85f, V_HEIGHT / 2f + 40f, 30f, 30f);
        guard = new Guard(V_WIDTH / 2f - 200f, V_HEIGHT / 2f);
        HUD = new HUD(V_WIDTH, V_HEIGHT);

        inventoryController = new InventoryController(player);

        TmxMapLoader.Parameters params = new TmxMapLoader.Parameters();
        params.textureMinFilter = Texture.TextureFilter.Nearest;
        params.textureMagFilter = Texture.TextureFilter.Nearest;

        map = new TmxMapLoader().load("map/untitled.tmx", params);
        mapRenderer = new OrthogonalTiledMapRenderer(map);
        scheduleController = new ScheduleController(V_WIDTH, V_HEIGHT);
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

        boolean scheduleBlocking = scheduleController.isBlockingGameplay();
        // Tam dung gameplay khi dang mo TKB hoac Bang diem
        boolean gameplayBlocked = scheduleBlocking || isGradeOpen;

        if (!gameplayBlocked) {
            mangoTree.update(delta, player);
            merchant.update(delta, player);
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
                    if (mangoTree.isPlayerInRange) {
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
                player.update(delta);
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

            if (isInventoryOpen && inventoryController.isShowTray() && !mangoTree.isPlayerInRange) {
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

        game.shapeRenderer.setProjectionMatrix(camera.combined);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        //drawDebugGrid();
        guard.renderDebug(game.shapeRenderer);
        game.shapeRenderer.end();

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        player.render(game.shapeRenderer);
        mangoTree.render(game.shapeRenderer);
        merchant.render(game.shapeRenderer);
        luckyMan.render(game.shapeRenderer);
        guard.renderBody(game.shapeRenderer);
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

        if (!isInventoryOpen && !luckyMan.isOpen() && !gameplayBlocked) {
            if (mangoTree.isPlayerInRange) {
                game.batch.getProjectionMatrix().setToOrtho2D(0, 0, V_WIDTH, V_HEIGHT);
                game.batch.begin();
                game.font.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
                game.font.draw(game.batch, "[E] Hai xoai", V_WIDTH / 2f - 45f, 60f);
                game.batch.end();
            } else if (merchant.isPlayerInRange) {
                game.batch.getProjectionMatrix().setToOrtho2D(0, 0, V_WIDTH, V_HEIGHT);
                game.batch.begin();
                game.font.setColor(com.badlogic.gdx.graphics.Color.GOLD);
                game.font.draw(game.batch, "[E] Cua hang (Ban do)", V_WIDTH / 2f - 80f, 60f);
                game.batch.end();
            } else if (luckyMan.isPlayerInRange) {
                game.batch.getProjectionMatrix().setToOrtho2D(0, 0, V_WIDTH, V_HEIGHT);
                game.batch.begin();
                game.font.setColor(com.badlogic.gdx.graphics.Color.MAGENTA);
                game.font.draw(game.batch, "[E] Lucky Man (Ca cuoc)", V_WIDTH / 2f - 82f, 60f);
                game.batch.end();
            }
        }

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
        float[] ys = { mangoTree.positionY, merchant.positionY, luckyMan.positionY, player.position.y };
        Runnable[] draws = {
                () -> mangoTree.render(game.batch),
                () -> merchant.render(game.batch),
                () -> luckyMan.render(game.batch),
                () -> player.render(game.batch)
        };

        // Draw higher Y first (farther back) and lower Y last (in front)
        Integer[] order = { 0, 1, 2, 3 };
        java.util.Arrays.sort(order, (a, b) -> Float.compare(ys[b], ys[a]));
        for (int idx : order) {
            draws[idx].run();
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
        mangoTree.dispose();
        merchant.dispose();
        luckyMan.dispose();
        map.dispose();
        mapRenderer.dispose();
        
    }
}