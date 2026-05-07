SET NAMES utf8mb4;

INSERT INTO categories (name, description) VALUES 
('电子产品', '手机电脑等电子设备'),
('服装鞋帽', '男女服装鞋子配饰'),
('家居用品', '家具厨具生活用品'),
('图书音像', '书籍音乐影视产品');

INSERT INTO products (name, description, price, stock, category_id, status) VALUES 
('iPhone 15', '苹果智能手机', 6999.00, 100, (SELECT id FROM categories WHERE name='电子产品' LIMIT 1), 1),
('华为Mate60', '华为旗舰手机', 5999.00, 80, (SELECT id FROM categories WHERE name='电子产品' LIMIT 1), 1),
('小米14', '小米智能手机', 3999.00, 120, (SELECT id FROM categories WHERE name='电子产品' LIMIT 1), 1),
('MacBook Pro', '苹果笔记本电脑', 12999.00, 50, (SELECT id FROM categories WHERE name='电子产品' LIMIT 1), 1),
('Nike运动鞋', '耐克跑步鞋', 899.00, 150, (SELECT id FROM categories WHERE name='服装鞋帽' LIMIT 1), 1),
('阿迪达斯T恤', '运动短袖衫', 299.00, 300, (SELECT id FROM categories WHERE name='服装鞋帽' LIMIT 1), 1),
('优衣库外套', '休闲夹克衫', 499.00, 100, (SELECT id FROM categories WHERE name='服装鞋帽' LIMIT 1), 1),
('宜家书桌', '简约办公桌', 599.00, 60, (SELECT id FROM categories WHERE name='家居用品' LIMIT 1), 1),
('台灯护眼', 'LED护眼灯', 199.00, 150, (SELECT id FROM categories WHERE name='家居用品' LIMIT 1), 1),
('收纳盒套装', '家用收纳盒', 89.00, 300, (SELECT id FROM categories WHERE name='家居用品' LIMIT 1), 1),
('三体小说', '刘慈欣科幻小说', 68.00, 500, (SELECT id FROM categories WHERE name='图书音像' LIMIT 1), 1),
('Python编程', 'Python入门教程', 79.00, 200, (SELECT id FROM categories WHERE name='图书音像' LIMIT 1), 1),
('经济学原理', '曼昆经济学书', 88.00, 150, (SELECT id FROM categories WHERE name='图书音像' LIMIT 1), 1);
