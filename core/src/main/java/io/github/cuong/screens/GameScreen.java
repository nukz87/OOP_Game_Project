package io.github.cuong.screens;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.github.cuong.Main;
import io.github.cuong.entities.*;
import io.github.cuong.managers.*;
import io.github.cuong.managers.Session;
import io.github.cuong.objects.*;
import io.github.cuong.ui.*;
import io.github.cuong.inventory.controller.InventoryController;

public class GameScreen implements Screen {
    public static final float V_WIDTH = 800f;
    public static final float V_HEIGHT = 480f;

    private OrthographicCamera camera;
    private Viewport viewport;

    private Player player;
    private TimeManager timeManager;
    private MangoTree mangoTree;
    private Guard guard;
    private HUD HUD;
    private InventoryController inventoryController;
    private ClassRoom classRoom;
    private ClassSession classSession;

    public List<Rectangle> obstacles;

    private boolean isInventoryOpen = false;

    private final Main game;

    public GameScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {

        camera = new OrthographicCamera();

        viewport = new FitViewport(V_WIDTH, V_HEIGHT, camera);
        viewport.apply();

        player = new Player(V_WIDTH / 2f, V_HEIGHT / 2f);
        timeManager = new TimeManager();
        mangoTree = new MangoTree(V_WIDTH / 2f, V_HEIGHT / 2f + 40, 30f, 30f);
        guard = new Guard(V_WIDTH / 2f - 200f, V_HEIGHT / 2f);
        classRoom = new ClassRoom("D9-105", 1000, 1000, 1024, 256);
        classSession = new ClassSession("Math", Session.FIXED_SESSIONS[0], Session.FIXED_SESSIONS[1], 1, classRoom, timeManager);
        
        obstacles = new ArrayList<>();
        obstacles.add(classRoom.bounds);

        HUD = new HUD(V_WIDTH, V_HEIGHT);
        inventoryController = new InventoryController(player);
    }

    @Override
    public void render(float delta) {
        mangoTree.update(delta, player);

        if (!isInventoryOpen) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                isInventoryOpen = true;
                inventoryController.openInventoryOnly();
            } else if (mangoTree.isPlayerInRange && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                isInventoryOpen = true;
                inventoryController.openHarvestMenu();
            }
        } else {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                isInventoryOpen = false;
                inventoryController.close();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                if (!inventoryController.isShowTray()) {
                    isInventoryOpen = false;
                    inventoryController.close();
                } else {
                    inventoryController.openInventoryOnly();
                }
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && inventoryController.isShowTray()) {
                isInventoryOpen = false;
                inventoryController.close();
            }
        }

        if (!isInventoryOpen) {
            player.update(delta, obstacles);
        } else {
            inventoryController.update(delta);
        }

        timeManager.update(delta);
        guard.update(delta, player);
        classRoom.update(delta, player);
        classSession.update(delta);

        if (isInventoryOpen && inventoryController.isShowTray() && !mangoTree.isPlayerInRange) {
            isInventoryOpen = false;
            inventoryController.close();
        }

        float lerp = 5.0f; // Tốc độ bám theo của camera
        camera.position.x += (player.position.x - camera.position.x) * lerp * delta;
        camera.position.y += (player.position.y - camera.position.y) * lerp * delta;
        camera.update();

        Gdx.gl.glClearColor(0.12f, 0.12f, 0.15f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.shapeRenderer.setProjectionMatrix(camera.combined);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        drawDebugGrid();
        guard.renderDebug(game.shapeRenderer);
        game.shapeRenderer.end();

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        player.render(game.shapeRenderer);
        mangoTree.render(game.shapeRenderer);
        guard.renderBody(game.shapeRenderer);
        
        game.shapeRenderer.end();

        if (isInventoryOpen) {
            inventoryController.render(game.shapeRenderer, game.batch, game.font);
        }

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        classRoom.render(game.batch);
        game.batch.end();

        game.batch.getProjectionMatrix().setToOrtho2D(0, 0, V_WIDTH, V_HEIGHT);
        game.batch.begin();
        game.font.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
        classSession.renderPrompt(game.batch, game.font, V_WIDTH);
        if (!isInventoryOpen && mangoTree.isPlayerInRange) {            
            game.font.draw(game.batch, "[SPACE] Hai xoai", V_WIDTH / 2f - 55f, 60f);
        }
        game.batch.end();

        HUD.renderShapes(game.shapeRenderer, player);
        HUD.renderText(game.batch, game.font, player, timeManager);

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
        viewport.update(width, height);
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
        classRoom.dispose();
    }
}
