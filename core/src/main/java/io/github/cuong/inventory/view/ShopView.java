package io.github.cuong.inventory.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.cuong.entities.Player;
import io.github.cuong.inventory.config.GameConfig;
import io.github.cuong.inventory.model.PlacedBlock;
import io.github.cuong.inventory.model.ShopUpgrade;
import io.github.cuong.inventory.model.StudyMaterial;
import io.github.cuong.schedule.model.SubjectGrade;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShopView {
    public enum ShopTab {
        SELL,
        UPGRADE,
        TAB3
    }

    // O ben trai de hien gia ban / thong tin nang cap
    public static final float PANEL_X = 40f;
    public static final float PANEL_Y = 175f;
    public static final float PANEL_WIDTH = 180f;
    public static final float PANEL_HEIGHT = 120f;

    // 3 Tab phia tren o ben trai
    public static final float TAB_Y = 310f;
    public static final float TAB_WIDTH = 72f;
    public static final float TAB_HEIGHT = 34f;
    public static final float TAB_SELL_X = 40f;
    public static final float TAB_UPGRADE_X = 116f;
    public static final float TAB_3_X = 192f;

    // Vung ke hang ben phai (cung vi tri voi Board)
    public static final float SHELF_AREA_X = GameConfig.BOARD_START_X;
    public static final float SHELF_AREA_Y = GameConfig.BOARD_START_Y;
    public static final float SHELF_AREA_W = GameConfig.BOARD_COLS * GameConfig.CELL_SIZE
            + (GameConfig.BOARD_COLS - 1) * GameConfig.CELL_GAP;
    public static final float SHELF_AREA_H = GameConfig.BOARD_ROWS * GameConfig.CELL_SIZE
            + (GameConfig.BOARD_ROWS - 1) * GameConfig.CELL_GAP;

    private static final int SHELF_COLS = 3;
    private static final int SHELF_ROWS = 3;
    private static final float ITEM_SIZE = 54f;

    private final Color boxBg = new Color(0.14f, 0.16f, 0.22f, 0.95f);
    private final Color boxBorder = new Color(0.35f, 0.40f, 0.55f, 1f);
    private final Color boxHighlight = new Color(0.2f, 0.8f, 0.4f, 1f);
    private final Color tabActiveBg = new Color(0.24f, 0.46f, 0.34f, 1f);
    private final Color tabInactiveBg = new Color(0.16f, 0.18f, 0.25f, 1f);
    private final Color shelfWood = new Color(0.42f, 0.28f, 0.16f, 1f);
    private final Color shelfShadow = new Color(0.25f, 0.16f, 0.09f, 1f);
    // Bo nho dem texture cho tai lieu on thi va vat pham nang cap
    private final Map<String, Texture> itemTextures = new HashMap<>();

    // Nap anh vat pham (chi load 1 lan va giu trong map)
    private Texture getItemTexture(String texturePath) {
        if (texturePath == null) {
            return null;
        }
        if (itemTextures.containsKey(texturePath)) {
            return itemTextures.get(texturePath);
        }
        FileHandle file = Gdx.files.internal(texturePath);
        if (!file.exists()) {
            itemTextures.put(texturePath, null);
            return null;
        }
        Texture texture = new Texture(file);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        itemTextures.put(texturePath, texture);
        return texture;
    }

    // Giai phong texture khi dong game
    public void dispose() {
        for (Texture tex : itemTextures.values()) {
            if (tex != null) {
                tex.dispose();
            }
        }
        itemTextures.clear();
    }

    public boolean isInsideShopPanel(float mouseX, float mouseY) {
        return mouseX >= PANEL_X && mouseX <= (PANEL_X + PANEL_WIDTH) &&
                mouseY >= PANEL_Y && mouseY <= (PANEL_Y + PANEL_HEIGHT);
    }

    private float getTabX(ShopTab tab) {
        switch (tab) {
            case SELL:
                return TAB_SELL_X;
            case UPGRADE:
                return TAB_UPGRADE_X;
            case TAB3:
            default:
                return TAB_3_X;
        }
    }

    public ShopTab getTouchedTab(float mouseX, float mouseY) {
        if (mouseY >= TAB_Y && mouseY <= TAB_Y + TAB_HEIGHT) {
            for (ShopTab tab : ShopTab.values()) {
                float tx = getTabX(tab);
                if (mouseX >= tx && mouseX <= tx + TAB_WIDTH) {
                    return tab;
                }
            }
        }
        return null;
    }

    private float getSlotX(int col) {
        float spacing = (SHELF_AREA_W - SHELF_COLS * ITEM_SIZE) / (SHELF_COLS + 1);
        return SHELF_AREA_X + spacing + col * (ITEM_SIZE + spacing);
    }

    private float getSlotY(int row) {
        // row 0 la ke tren cung, row 2 la ke duoi cung
        float rowHeight = SHELF_AREA_H / SHELF_ROWS;
        return SHELF_AREA_Y + SHELF_AREA_H - (row + 1) * rowHeight + 24f;
    }

    // Kiem tra chuot co nam trong o thu index tren ke 3x3 khong
    private boolean isPointInSlot(float mouseX, float mouseY, int index) {
        int row = index / SHELF_COLS;
        int col = index % SHELF_COLS;
        float x = getSlotX(col);
        float y = getSlotY(row);
        return mouseX >= x && mouseX <= x + ITEM_SIZE && mouseY >= y && mouseY <= y + ITEM_SIZE;
    }

    // Tim mon nang cap dang duoc tro chuot o Tab 2
    public ShopUpgrade getUpgradeAt(float mouseX, float mouseY, List<ShopUpgrade> upgrades) {
        if (upgrades == null) {
            return null;
        }
        for (int i = 0; i < upgrades.size() && i < SHELF_COLS * SHELF_ROWS; i++) {
            ShopUpgrade upg = upgrades.get(i);
            if (!upg.isPurchased() && isPointInSlot(mouseX, mouseY, i)) {
                return upg;
            }
        }
        return null;
    }

    // Tim tai lieu on thi dang duoc tro chuot o Tab 3
    public StudyMaterial getMaterialAt(float mouseX, float mouseY, List<StudyMaterial> materials) {
        if (materials == null) {
            return null;
        }
        for (int i = 0; i < materials.size() && i < SHELF_COLS * SHELF_ROWS; i++) {
            if (isPointInSlot(mouseX, mouseY, i)) {
                return materials.get(i);
            }
        }
        return null;
    }

    public void drawTabsShapes(ShapeRenderer shapeRenderer, ShopTab activeTab) {
        for (ShopTab tab : ShopTab.values()) {
            float tx = getTabX(tab);
            boolean active = (activeTab == tab);
            shapeRenderer.setColor(active ? boxHighlight : boxBorder);
            shapeRenderer.rect(tx - 2, TAB_Y - 2, TAB_WIDTH + 4, TAB_HEIGHT + 4);
            shapeRenderer.setColor(active ? tabActiveBg : tabInactiveBg);
            shapeRenderer.rect(tx, TAB_Y, TAB_WIDTH, TAB_HEIGHT);
        }
    }

    public void drawTabsText(SpriteBatch batch, BitmapFont font, ShopTab activeTab) {
        drawTabLabel(batch, font, ShopTab.SELL, "BAN DO", 10f, activeTab);
        drawTabLabel(batch, font, ShopTab.UPGRADE, "NANG CAP", 3f, activeTab);
        drawTabLabel(batch, font, ShopTab.TAB3, "TAI LIEU", 4f, activeTab);
    }

    private void drawTabLabel(SpriteBatch batch, BitmapFont font, ShopTab tab,
            String label, float offsetX, ShopTab activeTab) {
        font.setColor(activeTab == tab ? Color.WHITE : Color.LIGHT_GRAY);
        font.draw(batch, label, getTabX(tab) + offsetX, TAB_Y + 22f);
    }

    private void drawLeftPanelBox(ShapeRenderer shapeRenderer, boolean highlighted) {
        shapeRenderer.setColor(highlighted ? boxHighlight : boxBorder);
        shapeRenderer.rect(PANEL_X - 2, PANEL_Y - 2, PANEL_WIDTH + 4, PANEL_HEIGHT + 4);

        shapeRenderer.setColor(boxBg);
        shapeRenderer.rect(PANEL_X, PANEL_Y, PANEL_WIDTH, PANEL_HEIGHT);
    }

    public void drawBackground(ShapeRenderer shapeRenderer, boolean isHoveringShop, PlacedBlock hoveredBlock) {
        drawLeftPanelBox(shapeRenderer, hoveredBlock != null || isHoveringShop);
    }

    public void drawUpgradeInfoBackground(ShapeRenderer shapeRenderer, ShopUpgrade hoveredUpgrade) {
        drawLeftPanelBox(shapeRenderer, hoveredUpgrade != null);
    }

    private void drawShelfFrameAndPlanks(ShapeRenderer shapeRenderer) {
        // Nen ke hang
        shapeRenderer.setColor(boxBorder);
        shapeRenderer.rect(SHELF_AREA_X - 2, SHELF_AREA_Y - 2, SHELF_AREA_W + 4, SHELF_AREA_H + 4);
        shapeRenderer.setColor(boxBg);
        shapeRenderer.rect(SHELF_AREA_X, SHELF_AREA_Y, SHELF_AREA_W, SHELF_AREA_H);

        // Ve 3 tang ke go
        for (int r = 0; r < SHELF_ROWS; r++) {
            float shelfY = getSlotY(r) - 10f;
            shapeRenderer.setColor(shelfShadow);
            shapeRenderer.rect(SHELF_AREA_X + 12f, shelfY - 4f, SHELF_AREA_W - 24f, 4f);
            shapeRenderer.setColor(shelfWood);
            shapeRenderer.rect(SHELF_AREA_X + 12f, shelfY, SHELF_AREA_W - 24f, 8f);
        }
    }

    // Ve khung nen + 6 o tai lieu on thi o Tab 3 (TAI LIEU)
    public void drawMaterialsShapes(ShapeRenderer shapeRenderer, List<StudyMaterial> materials,
            StudyMaterial hoveredMaterial) {
        drawLeftPanelBox(shapeRenderer, hoveredMaterial != null);
        drawShelfFrameAndPlanks(shapeRenderer);

        if (materials == null) {
            return;
        }
        for (int i = 0; i < materials.size() && i < SHELF_COLS * SHELF_ROWS; i++) {
            StudyMaterial mat = materials.get(i);
            int row = i / SHELF_COLS;
            int col = i % SHELF_COLS;
            float x = getSlotX(col);
            float y = getSlotY(row);

            // To vien vang khi di chuot qua o tai lieu
            boolean isHovered = (mat == hoveredMaterial);
            shapeRenderer.setColor(isHovered ? Color.YELLOW : Color.DARK_GRAY);
            shapeRenderer.rect(x - 3f, y - 3f, ITEM_SIZE + 6f, ITEM_SIZE + 6f);

            // Neu co anh PNG thi ve nen toi nhe de anh sach noi bat; chua co anh thi to mau fallback
            if (getItemTexture(mat.getTexturePath()) != null) {
                shapeRenderer.setColor(0.18f, 0.21f, 0.27f, 1f);
            } else {
                shapeRenderer.setColor(mat.getColor());
            }
            shapeRenderer.rect(x, y, ITEM_SIZE, ITEM_SIZE);

            // Nen toi nho o goc tren phai de chu bac diem (D..A) doc ro tren nen sach
            shapeRenderer.setColor(0.08f, 0.10f, 0.14f, 0.85f);
            shapeRenderer.rect(x + ITEM_SIZE - 22f, y + ITEM_SIZE - 16f, 22f, 16f);
        }
    }

    // Ve thong tin tai lieu (khung trai), bac diem hien tai tren o va gia vang o Tab 3
    public void drawMaterialsText(SpriteBatch batch, BitmapFont font, List<StudyMaterial> materials,
            StudyMaterial hoveredMaterial, Player player,
            String notificationText, float notificationTimer, Color notificationColor) {
        font.setColor(Color.WHITE);
        font.draw(batch, "TAI LIEU ON THI:", PANEL_X + 15f, PANEL_Y + 96f);

        if (hoveredMaterial != null) {
            SubjectGrade sg = player != null ? player.getSubjectGrade(hoveredMaterial.getSubjectIndex()) : null;
            boolean isMax = sg != null && sg.isMaxGrade();

            // Hien gia hoac trang thai da dat diem A
            font.setColor(isMax ? Color.GREEN : Color.YELLOW);
            font.draw(batch, isMax ? "DA DAT A" : hoveredMaterial.getPrice() + " G", PANEL_X + 15f, PANEL_Y + 72f);

            // Hien ten tai lieu mon hoc
            font.setColor(Color.CYAN);
            font.draw(batch, hoveredMaterial.getName(), PANEL_X + 15f, PANEL_Y + 46f);

            // Hien bac diem hien tai -> bac diem sau khi mua
            font.setColor(Color.LIGHT_GRAY);
            if (sg != null) {
                String gradeText = isMax
                        ? "Diem: " + sg.getGrade().getLabel() + " (Toi da)"
                        : "Diem: " + sg.getGrade().getLabel() + " -> " + sg.getGrade().next().getLabel();
                font.draw(batch, gradeText, PANEL_X + 15f, PANEL_Y + 24f);
            }
        } else {
            font.setColor(Color.GRAY);
            font.draw(batch, "---", PANEL_X + 15f, PANEL_Y + 72f);
        }

        font.setColor(Color.WHITE);
        font.draw(batch, "TAI LIEU ON THI", SHELF_AREA_X + 100f, SHELF_AREA_Y + SHELF_AREA_H + 24f);

        if (materials != null) {
            for (int i = 0; i < materials.size() && i < SHELF_COLS * SHELF_ROWS; i++) {
                StudyMaterial mat = materials.get(i);
                SubjectGrade sg = player != null ? player.getSubjectGrade(mat.getSubjectIndex()) : null;
                boolean isMax = sg != null && sg.isMaxGrade();

                int row = i / SHELF_COLS;
                int col = i % SHELF_COLS;
                float x = getSlotX(col);
                float y = getSlotY(row);

                // Ve anh tai lieu can giua gon trong o 54x54 (chua le 2px moi canh)
                Texture tex = getItemTexture(mat.getTexturePath());
                if (tex != null) {
                    batch.setColor(Color.WHITE);
                    batch.draw(tex, x + 2f, y + 2f, ITEM_SIZE - 4f, ITEM_SIZE - 4f);
                }

                // Ve bac diem hien tai o goc tren phai o vuong
                if (sg != null) {
                    font.setColor(isMax ? Color.GREEN : Color.YELLOW);
                    font.draw(batch, sg.getGrade().getLabel(), x + ITEM_SIZE - 19f, y + ITEM_SIZE - 3f);
                }

                // Ve gia vang (hoac MAX neu da dat A) ben duoi o
                font.setColor(isMax ? Color.GREEN : Color.GOLD);
                font.draw(batch, isMax ? "MAX" : mat.getPrice() + "G", x + 10f, y - 13f);
            }
        }

        drawNotification(batch, font, notificationText, notificationTimer, notificationColor);
    }

    public void drawShelvesShapes(ShapeRenderer shapeRenderer, List<ShopUpgrade> upgrades, ShopUpgrade hoveredUpgrade) {
        drawShelfFrameAndPlanks(shapeRenderer);

        // Ve cac vat pham nang cap (o vuong) tren ke
        if (upgrades == null) {
            return;
        }
        for (int i = 0; i < upgrades.size() && i < SHELF_COLS * SHELF_ROWS; i++) {
            ShopUpgrade upg = upgrades.get(i);
            if (upg.isPurchased()) {
                continue;
            }
            int row = i / SHELF_COLS;
            int col = i % SHELF_COLS;
            float x = getSlotX(col);
            float y = getSlotY(row);

            boolean isHovered = (upg == hoveredUpgrade);
            shapeRenderer.setColor(isHovered ? Color.YELLOW : Color.DARK_GRAY);
            shapeRenderer.rect(x - 3f, y - 3f, ITEM_SIZE + 6f, ITEM_SIZE + 6f);

            if (getItemTexture(upg.getTexturePath()) != null) {
                shapeRenderer.setColor(0.16f, 0.16f, 0.22f, 1f);
            } else {
                shapeRenderer.setColor(upg.getColor());
            }
            shapeRenderer.rect(x, y, ITEM_SIZE, ITEM_SIZE);
        }
    }

    public void drawShelvesText(SpriteBatch batch, BitmapFont font, List<ShopUpgrade> upgrades) {
        font.setColor(Color.WHITE);
        font.draw(batch, "KE HANG NANG CAP", SHELF_AREA_X + 95f, SHELF_AREA_Y + SHELF_AREA_H + 24f);

        if (upgrades == null) {
            return;
        }
        for (int i = 0; i < upgrades.size() && i < SHELF_COLS * SHELF_ROWS; i++) {
            ShopUpgrade upg = upgrades.get(i);
            if (upg.isPurchased()) {
                continue;
            }
            int row = i / SHELF_COLS;
            int col = i % SHELF_COLS;
            float x = getSlotX(col);
            float y = getSlotY(row);

            Texture tex = getItemTexture(upg.getTexturePath());
            if (tex != null) {
                batch.setColor(Color.WHITE);
                batch.draw(tex, x + 2f, y + 2f, ITEM_SIZE - 4f, ITEM_SIZE - 4f);
            }

            // Hien gia nho ngay duoi thanh ke
            font.setColor(Color.GOLD);
            font.draw(batch, upg.getPrice() + "G", x + 10f, y - 13f);
        }
    }

    public void drawTextAndAvatar(SpriteBatch batch, BitmapFont font,
            PlacedBlock hoveredBlock,
            int playerGold,
            String notificationText,
            float notificationTimer,
            Color notificationColor) {
        font.setColor(Color.WHITE);
        font.draw(batch, "GIA BAN:", PANEL_X + 20f, PANEL_Y + 92f);

        if (hoveredBlock != null) {
            font.setColor(Color.YELLOW);
            font.draw(batch, hoveredBlock.getBlock().getPrice() + " G", PANEL_X + 20f, PANEL_Y + 62f);
        } else {
            font.setColor(Color.GRAY);
            font.draw(batch, "---", PANEL_X + 20f, PANEL_Y + 62f);
        }

        drawNotification(batch, font, notificationText, notificationTimer, notificationColor);
    }

    public void drawUpgradeInfoText(SpriteBatch batch, BitmapFont font,
            ShopUpgrade hoveredUpgrade,
            String notificationText,
            float notificationTimer,
            Color notificationColor) {
        font.setColor(Color.WHITE);
        font.draw(batch, "GIA NANG CAP:", PANEL_X + 15f, PANEL_Y + 96f);

        if (hoveredUpgrade != null) {
            font.setColor(Color.YELLOW);
            font.draw(batch, hoveredUpgrade.getPrice() + " G", PANEL_X + 15f, PANEL_Y + 72f);

            font.setColor(Color.CYAN);
            font.draw(batch, hoveredUpgrade.getName(), PANEL_X + 15f, PANEL_Y + 46f);

            font.setColor(Color.LIGHT_GRAY);
            font.draw(batch, hoveredUpgrade.getDescription(), PANEL_X + 15f, PANEL_Y + 24f);
        } else {
            font.setColor(Color.GRAY);
            font.draw(batch, "---", PANEL_X + 15f, PANEL_Y + 72f);
        }

        drawNotification(batch, font, notificationText, notificationTimer, notificationColor);
    }

    private void drawNotification(SpriteBatch batch, BitmapFont font,
            String notificationText, float notificationTimer, Color notificationColor) {
        if (notificationTimer > 0f && notificationText != null) {
            font.setColor(notificationColor != null ? notificationColor : Color.GREEN);
            font.draw(batch, notificationText, PANEL_X, PANEL_Y - 15f);
        }
    }
}
