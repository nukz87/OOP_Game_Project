package io.github.cuong;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import io.github.cuong.inventory.asset.AssetLoader;
import io.github.cuong.managers.AudioManager;
import io.github.cuong.screens.OpeningScreen;

public class Main extends Game {
    public static final float V_WIDTH = 800f;
    public static final float V_HEIGHT = 480f;

    public ShapeRenderer shapeRenderer;
    public SpriteBatch batch;
    public BitmapFont font;
    public BitmapFont headingFont;
    public BitmapFont titleFont;

    @Override
    public void create() {
        // Initialize asset loader first (generates default textures)
        AssetLoader assetLoader = AssetLoader.getInstance();

        // Load custom textures from assets/textures/shapes/
        String[] shapeNames = { "single", "square2x2", "square3x3", "bar4", "bar3" };
        for (String shapeName : shapeNames) {
            assetLoader.loadTexture(shapeName, "textures/shapes/" + shapeName + ".png");
        }

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/JetBrainsMono-Medium.ttf"));
        font = generateFont(generator, 14);
        headingFont = generateFont(generator, 20);
        titleFont = generateFont(generator, 32);
        generator.dispose();

        this.setScreen(new OpeningScreen(this));
    }

    private BitmapFont generateFont(FreeTypeFontGenerator generator, int size) {
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = size;
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS
                + "àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ"
                + "ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ";
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;
        parameter.borderWidth = 0.5f;
        parameter.borderColor = new Color(0, 0, 0, 0.75f);
        return generator.generateFont(parameter);
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
        headingFont.dispose();
        titleFont.dispose();
        AssetLoader.getInstance().dispose();
        AudioManager.getInstance().dispose();
    }
}
