package io.github.cuong.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.cuong.entities.Player;

/**
 * LuckyMan NPC on the map.
 * Player presses E near LuckyMan to open an Even/Odd (1-10) gold betting
 * screen.
 */
public class LuckyMan {
    private static final float PANEL_X = 40f;
    private static final float PANEL_Y = 65f;
    private static final float PANEL_W = 440f;
    private static final float PANEL_H = 350f;

    private static final float ROLL_BOX_W = 180f;
    private static final float ROLL_BOX_H = 180f;
    private static final float ROLL_BOX_X = 550f;
    private static final float ROLL_BOX_Y = PANEL_Y + (PANEL_H - ROLL_BOX_H) / 2f;
    private static final int BET_STEP = 10;

    // Kết quả định sẵn (các số từ 1 đến 10) cho 10 lần chơi đầu tiên.
    // Từ lần thứ 11 trở đi sẽ roll ngẫu nhiên thực sự từ 1 đến 10.
    private static final int[] SCRIPTED_FIRST_10_ROLLS = {
            2, 4, 7, 6, 3,
            8, 10, 1, 4, 2
    };
    private int rollCount = 0;

    public float positionX;
    public float positionY;
    public float width;
    public float height;

    private final Rectangle interactArea;
    public boolean isPlayerInRange = false;
    private final MapObjectSprite sprite;

    private boolean open = false;
    private int betAmount = 0;
    private Integer lastRolledNumber = null;
    private String resultText = "Chọn mức thử rồi chọn Chẵn hoặc Lẻ!";
    private Color resultColor = Color.LIGHT_GRAY;

    private final Rectangle decButton = new Rectangle(PANEL_X + 65f, 255f, 44f, 40f);
    private final Rectangle incButton = new Rectangle(PANEL_X + 331f, 255f, 44f, 40f);
    private final Rectangle pct25Button = new Rectangle(PANEL_X + 65f, 200f, 95f, 36f);
    private final Rectangle pct50Button = new Rectangle(PANEL_X + 172f, 200f, 95f, 36f);
    private final Rectangle pct100Button = new Rectangle(PANEL_X + 280f, 200f, 95f, 36f);
    private final Rectangle evenButton = new Rectangle(PANEL_X + 65f, 130f, 145f, 46f);
    private final Rectangle oddButton = new Rectangle(PANEL_X + 230f, 130f, 145f, 46f);

    private final Vector3 touchPos = new Vector3();
    private final GlyphLayout layout = new GlyphLayout();

    public LuckyMan(float positionX, float positionY, float width, float height) {
        this.positionX = positionX;
        this.positionY = positionY;
        this.width = width;
        this.height = height;
        this.interactArea = new Rectangle(positionX - 20f, positionY - 20f, width + 40f, height + 40f);
        this.sprite = new MapObjectSprite("objects/luckyman/luckyman");
    }

    public void update(float delta, Player player) {
        isPlayerInRange = interactArea.overlaps(player.hitbox);
        sprite.update(delta);
    }

    public void open(Player player) {
        this.open = true;
        int gold = player != null ? player.gold : 0;
        this.betAmount = gold > 0 ? Math.min(BET_STEP, gold) : 0;
        this.lastRolledNumber = null;
        this.resultText = "Chọn mức thử rồi chọn Chẵn hoặc Lẻ!";
        this.resultColor = Color.LIGHT_GRAY;
    }

    public void close() {
        this.open = false;
    }

    public boolean isOpen() {
        return open;
    }

    public void handleInput(Viewport uiViewport, Player player) {
        if (!open || player == null) {
            return;
        }

        betAmount = MathUtils.clamp(betAmount, 0, player.gold);

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            adjustBet(-BET_STEP, player);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            adjustBet(BET_STEP, player);
        }

        if (!Gdx.input.justTouched()) {
            return;
        }

        touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        uiViewport.unproject(touchPos);
        float mx = touchPos.x;
        float my = touchPos.y;

        if (decButton.contains(mx, my)) {
            adjustBet(-BET_STEP, player);
        } else if (incButton.contains(mx, my)) {
            adjustBet(BET_STEP, player);
        } else if (pct25Button.contains(mx, my)) {
            setBetPercent(0.25f, player);
        } else if (pct50Button.contains(mx, my)) {
            setBetPercent(0.50f, player);
        } else if (pct100Button.contains(mx, my)) {
            setBetPercent(1.00f, player);
        } else if (evenButton.contains(mx, my)) {
            rollEvenOdd(true, player);
        } else if (oddButton.contains(mx, my)) {
            rollEvenOdd(false, player);
        }
    }

    private void adjustBet(int deltaAmount, Player player) {
        if (player.gold <= 0) {
            betAmount = 0;
            return;
        }
        betAmount = MathUtils.clamp(betAmount + deltaAmount, 0, player.gold);
    }

    private void setBetPercent(float ratio, Player player) {
        if (player.gold <= 0) {
            betAmount = 0;
            return;
        }
        int computed = Math.round(player.gold * ratio);
        betAmount = MathUtils.clamp(Math.max(1, computed), 0, player.gold);
    }

    private void rollEvenOdd(boolean choseEven, Player player) {
        if (betAmount <= 0 || betAmount > player.gold) {
            resultText = player.gold <= 0 ? "Bạn không có vàng để thử!" : "Mức thử phải lớn hơn 0!";
            resultColor = Color.YELLOW;
            return;
        }

        int rolled = rollNumber();
        lastRolledNumber = rolled;
        boolean rolledEven = (rolled % 2 == 0);
        String parityLabel = rolledEven ? "CHAN" : "LE";

        if (choseEven == rolledEven) {
            player.gold += betAmount;
            resultText = "Ra so " + rolled + " (" + parityLabel + ") - THANG +" + betAmount + " G!";
            resultColor = Color.GREEN;
        } else {
            player.gold -= betAmount;
            resultText = "Ra so " + rolled + " (" + parityLabel + ") - THUA -" + betAmount + " G!";
            resultColor = Color.RED;
        }

        betAmount = MathUtils.clamp(betAmount, 0, player.gold);
    }

    private int rollNumber() {
        if (rollCount < SCRIPTED_FIRST_10_ROLLS.length) {
            return MathUtils.clamp(SCRIPTED_FIRST_10_ROLLS[rollCount++], 1, 10);
        }
        rollCount++;
        return MathUtils.random(1, 10);
    }

    public void render(ShapeRenderer shapeRenderer) {
        if (!sprite.hasTexture()) {
            shapeRenderer.setColor(Color.MAGENTA);
            shapeRenderer.rect(positionX, positionY, width, height);
        }
    }

    public void render(SpriteBatch batch) {
        sprite.render(batch, positionX, positionY, width, height);
    }

    public void renderUI(ShapeRenderer shapeRenderer, SpriteBatch batch, BitmapFont font, Viewport uiViewport,
            Player player) {
        if (!open) {
            return;
        }

        uiViewport.apply();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(uiViewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Dark fullscreen backdrop
        shapeRenderer.setColor(0f, 0f, 0f, 0.65f);
        shapeRenderer.rect(0f, 0f, uiViewport.getWorldWidth(), uiViewport.getWorldHeight());

        // Panel border & background
        shapeRenderer.setColor(0.85f, 0.68f, 0.22f, 1f);
        shapeRenderer.rect(PANEL_X - 3f, PANEL_Y - 3f, PANEL_W + 6f, PANEL_H + 6f);
        shapeRenderer.setColor(0.11f, 0.12f, 0.18f, 0.96f);
        shapeRenderer.rect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H);

        // Right box for rolled number
        shapeRenderer.setColor(0.85f, 0.68f, 0.22f, 1f);
        shapeRenderer.rect(ROLL_BOX_X - 3f, ROLL_BOX_Y - 3f, ROLL_BOX_W + 6f, ROLL_BOX_H + 6f);
        shapeRenderer.setColor(0.11f, 0.12f, 0.18f, 0.96f);
        shapeRenderer.rect(ROLL_BOX_X, ROLL_BOX_Y, ROLL_BOX_W, ROLL_BOX_H);

        // Bet display box
        shapeRenderer.setColor(0.18f, 0.20f, 0.28f, 1f);
        shapeRenderer.rect(PANEL_X + 117f, 255f, 206f, 40f);

        // Arrow & percentage buttons
        drawButtonShape(shapeRenderer, decButton, 0.28f, 0.30f, 0.42f);
        drawButtonShape(shapeRenderer, incButton, 0.28f, 0.30f, 0.42f);
        drawButtonShape(shapeRenderer, pct25Button, 0.22f, 0.38f, 0.52f);
        drawButtonShape(shapeRenderer, pct50Button, 0.22f, 0.38f, 0.52f);
        drawButtonShape(shapeRenderer, pct100Button, 0.22f, 0.38f, 0.52f);

        // Even / Odd choice buttons
        drawButtonShape(shapeRenderer, evenButton, 0.18f, 0.55f, 0.32f);
        drawButtonShape(shapeRenderer, oddButton, 0.65f, 0.24f, 0.24f);

        shapeRenderer.end();

        batch.setProjectionMatrix(uiViewport.getCamera().combined);
        batch.begin();

        drawCenteredText(batch, font, "LUCKY MAN - CHẴN LẺ (1 - 10)", PANEL_X + PANEL_W / 2f, 392f, Color.GOLD);
        drawCenteredText(batch, font, "Vàng hiện có: " + (player != null ? player.gold : 0) + " G",
                PANEL_X + PANEL_W / 2f, 348f, Color.WHITE);

        drawCenteredText(batch, font, "<", decButton.x + decButton.width / 2f, decButton.y + 26f, Color.WHITE);
        drawCenteredText(batch, font, ">", incButton.x + incButton.width / 2f, incButton.y + 26f, Color.WHITE);
        drawCenteredText(batch, font, betAmount + " G", PANEL_X + PANEL_W / 2f, 281f, Color.GOLD);

        drawCenteredText(batch, font, "25%", pct25Button.x + pct25Button.width / 2f, pct25Button.y + 24f, Color.WHITE);
        drawCenteredText(batch, font, "50%", pct50Button.x + pct50Button.width / 2f, pct50Button.y + 24f, Color.WHITE);
        drawCenteredText(batch, font, "100%", pct100Button.x + pct100Button.width / 2f, pct100Button.y + 24f,
                Color.WHITE);

        drawCenteredText(batch, font, "CHẴN", evenButton.x + evenButton.width / 2f, evenButton.y + 29f, Color.WHITE);
        drawCenteredText(batch, font, "LẺ", oddButton.x + oddButton.width / 2f, oddButton.y + 29f, Color.WHITE);

        drawCenteredText(batch, font, resultText, PANEL_X + PANEL_W / 2f, 106f, resultColor);
        drawCenteredText(batch, font, "[E / ESC] Đóng", PANEL_X + PANEL_W / 2f, 82f, Color.LIGHT_GRAY);

        if (lastRolledNumber != null) {
            float rollCenterX = ROLL_BOX_X + ROLL_BOX_W / 2f;
            float rollCenterY = ROLL_BOX_Y + ROLL_BOX_H / 2f;
            boolean isEven = (lastRolledNumber % 2 == 0);

            float oldScaleX = font.getData().scaleX;
            float oldScaleY = font.getData().scaleY;
            font.getData().setScale(4f);
            drawCenteredText(batch, font, String.valueOf(lastRolledNumber), rollCenterX, rollCenterY + 35f,
                    resultColor);
            font.getData().setScale(1.3f);
            drawCenteredText(batch, font, isEven ? "CHẴN" : "LẺ", rollCenterX, rollCenterY - 35f, resultColor);
            font.getData().setScale(oldScaleX, oldScaleY);
        }

        batch.end();
    }

    private void drawButtonShape(ShapeRenderer shapeRenderer, Rectangle rect, float r, float g, float b) {
        shapeRenderer.setColor(r, g, b, 1f);
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
    }

    private void drawCenteredText(SpriteBatch batch, BitmapFont font, String text, float centerX, float y, Color color) {

        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, layout, centerX - layout.width / 2f, y);
    }

    public void dispose() {
        sprite.dispose();
    }
}
