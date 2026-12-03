Đặt ảnh PNG cho các vật thể trên map vào các thư mục sau:

1. Cây xoài (MangoTree):
   assets/objects/mango_tree/
   - Ảnh tĩnh: mango_tree.png
   - Hoặc animation 4 frame: mango_tree_0.png .. mango_tree_3.png

2. Cửa hàng / Thương nhân (Merchant / Shop):
   assets/objects/shop/
   - Ảnh tĩnh: shop.png
   - Hoặc animation 4 frame: shop_0.png .. shop_3.png

3. Vật phẩm nâng cấp trong Shop (50x50 px hoặc 64x64 px):
   assets/objects/upgrades/
   - stam_1.png (STAMINA +30)
   - stam_2.png (STAMINA +50)
   - inv_1.png  (TUI TRUNG 6x6)
   - inv_2.png  (TUI LON 8x8)
   - harv_1.png (HAI NHANH +40%)

Ghi chú:
- Nếu chưa có ảnh, game sẽ tự động vẽ khối màu placeholder như cũ (không bị lỗi).
- Để thêm vật thể mới trên map, chỉ cần tạo class dùng MapObjectSprite("objects/<ten>/<ten>").
