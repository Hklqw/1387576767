-- 修复数据库编码问题
-- Fix database encoding issue for Chinese characters

SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 确保数据库使用 UTF8MB4 编码
ALTER DATABASE online_mall CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 清空并重新插入分类数据
DELETE FROM order_items;
DELETE FROM orders;
DELETE FROM cart_items;
DELETE FROM products;
DELETE FROM categories;

-- 重新插入分类数据
INSERT INTO categories (name, description) VALUES 
('电子产品', '手机、电脑等电子设备'),
('服装鞋帽', '男女服装、鞋子配饰'),
('家居用品', '家具、厨具等生活用品'),
('图书音像', '书籍、音乐、影视产品');

-- 重新插入商品数据
INSERT INTO products (name, description, price, stock, category_id, image_url, status) VALUES 
('iPhone 15 Pro', '苹果最新款智能手机，A17 Pro芯片，钛金属设计', 7999.00, 50, 1, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/iphone-15-pro-finish-select-202309-6-1inch_GEO_CN?wid=800&hei=800&fmt=jpeg&qlt=90', 1),
('MacBook Air M2', '轻薄便携笔记本电脑，M2芯片，13.6英寸Liquid视网膜显示屏', 9499.00, 30, 1, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/macbook-air-midnight-select-20220606?wid=800&hei=800&fmt=jpeg&qlt=90', 1),
('小米智能手环8', '健康监测，睡眠分析，150+运动模式，16天续航', 249.00, 150, 1, 'https://cdn.cnbj1.fds.api.mi-img.com/product-images/xiaomiband8/6.jpg', 1),
('华为Mate60', '华为旗舰手机，麒麟芯片，卫星通话', 5999.00, 80, 1, 'https://via.placeholder.com/400x400?text=Mate60', 1),
('Nike Air Jordan 1', '经典篮球鞋款，高帮设计，黑红配色', 1299.00, 100, 2, 'https://static.nike.com/a/images/t_PDP_1280_v1/f_auto,q_auto:eco/99486859-0ff3-46b4-949b-2d16af2ad421/air-jordan-1-retro-high-og-shoes-Vb02DL.png', 1),
('阿迪达斯运动T恤', '男士运动短袖T恤，透气速干面料，黑色', 299.00, 200, 2, 'https://via.placeholder.com/400x400?text=Adidas+Tshirt', 1),
('优衣库外套', '休闲夹克衫，轻薄保暖', 499.00, 100, 2, 'https://via.placeholder.com/400x400?text=Uniqlo+Jacket', 1),
('李宁运动鞋', '专业跑步鞋，减震透气', 599.00, 120, 2, 'https://via.placeholder.com/400x400?text=LiNing+Shoes', 1),
('宜家马尔姆书桌', '简约现代办公书桌，140x65cm，白色橡木纹', 599.00, 20, 3, 'https://www.ikea.cn/cn/zh/images/products/malm-shu-zhuo__0735977_pe740314_s5.jpg', 1),
('北欧风格落地灯', '现代简约客厅卧室落地灯，LED护眼调光', 459.00, 35, 3, 'https://via.placeholder.com/400x400?text=Floor+Lamp', 1),
('收纳盒套装', '家用收纳盒，多规格组合', 89.00, 300, 3, 'https://via.placeholder.com/400x400?text=Storage+Box', 1),
('智能台灯', 'LED护眼台灯，触控调光', 199.00, 150, 3, 'https://via.placeholder.com/400x400?text=Desk+Lamp', 1),
('《深入理解Java虚拟机》', '周志明著，JVM高级特性与最佳实践，第3版', 129.00, 80, 4, 'https://img3m4.ddimg.cn/94/27/29132924-1_w_2.jpg', 1),
('《三体》', '刘慈欣科幻小说，全三册', 68.00, 500, 4, 'https://via.placeholder.com/400x400?text=Three+Body', 1),
('Python编程从入门到实践', 'Python入门教程，经典畅销书', 79.00, 200, 4, 'https://via.placeholder.com/400x400?text=Python+Book', 1),
('《经济学原理》', '曼昆经济学教材，微观宏观合集', 88.00, 150, 4, 'https://via.placeholder.com/400x400?text=Economics', 1);

SELECT '数据修复完成！请刷新网页查看效果。' AS message;
