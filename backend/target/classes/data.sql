-- 清空现有数据（如果适用，或者依赖 DDL-auto）
-- DELETE FROM sales_statistics;
-- DELETE FROM order_items;
-- DELETE FROM cart_items;
-- DELETE FROM products;
-- DELETE FROM categories;

-- 插入商品分类数据
INSERT INTO categories (name, description) VALUES 
('手机通讯', '智能手机、老人机、对讲机'),
('电脑办公', '笔记本、台式机、平板电脑、外设'),
('摄影摄像', '相机、镜头、无人机、摄像机'),
('数码配件', '数据线、充电器、移动电源'),
('智能家居', '智能音箱、监控、智能家电'),
('影音娱乐', '耳机、音响、播放器');

-- 插入商品数据
INSERT INTO products (name, description, price, stock, category_id, image_url, status) VALUES 
-- 1. 手机通讯
('iPhone 15 Pro Max', '苹果旗舰手机，A17 Pro芯片，5倍光学变焦', 9999.00, 100, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_01_iphone15promax.png', 1),
('Huawei Mate 60 Pro', '华为旗舰，卫星通话，玄武架构', 6999.00, 50, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_02_huawei_mate60.png', 1),
('Xiaomi 14 Ultra', '徕卡光学全焦段四摄，第三代骁龙8', 6499.00, 80, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_03_xiaomi14ultra.png', 1),
('Samsung Galaxy S24 Ultra', 'AI手机，钛金属边框，S Pen', 9699.00, 60, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_04_samsung_s24ultra.png', 1),
('OPPO Find X7 Ultra', '双潜望四主摄，哈苏大师影像', 5999.00, 70, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_05_oppo_findx7.png', 1),
('vivo X100 Pro', '蔡司APO超级长焦，天玑9300', 4999.00, 90, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_06_vivo_x100pro.png', 1),
('Honor Magic6 Pro', '单反级鹰眼相机，荣耀巨犀玻璃', 5699.00, 65, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_07_honor_magic6.png', 1),
('Redmi K70 Pro', '第三代骁龙8，2K中国屏', 3299.00, 150, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_08_redmi_k70pro.png', 1),
('OnePlus 12', '十年旗舰超越之作，2K东方屏', 4299.00, 85, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_09_oneplus12.png', 1),
('Nokia 3210 4G', '经典复刻，4G全网通，超长待机', 399.00, 200, (SELECT id FROM categories WHERE name='手机通讯'), '/uploads/product_10_nokia3210.png', 1),

-- 2. 电脑办公
('MacBook Pro 14', 'M3 Pro芯片，深空黑色，18GB+512GB', 16999.00, 30, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_11_macbookpro14.png', 1),
('Lenovo ThinkPad X1 Carbon', '商务旗舰，超轻薄碳纤维，酷睿Ultra7', 14999.00, 25, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_12_thinkpad_x1.png', 1),
('Dell XPS 13', '无边框设计，3.5K OLED触控屏', 12999.00, 40, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_13_dell_xps13.png', 1),
('HP OMEN 暗影精灵 10', 'i9-14900HX，RTX4060，240Hz电竞屏', 8999.00, 55, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_14_hp_omen.png', 1),
('ASUS ROG 枪神 8', 'i9-14900HX，RTX4070，星云屏', 12999.00, 45, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_15_asus_rog.png', 1),
('iPad Pro 11', 'M4芯片，超薄机身，OLED显示屏', 7999.00, 80, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_16_ipadpro11.png', 1),
('Microsoft Surface Pro 9', '二合一平板电脑，120Hz高刷屏', 8688.00, 35, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_17_surface_pro9.png', 1),
('Logitech MX Master 3S', '无线蓝牙鼠标，人体工学，8000 DPI', 899.00, 120, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_18_mx_master3s.png', 1),
('Keychron K2 Pro', '机械键盘，无线蓝牙双模，热插拔', 498.00, 90, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_19_keychron_k2.png', 1),
('Epson L3251', '墨仓式打印机，无线打印，微信打印', 999.00, 60, (SELECT id FROM categories WHERE name='电脑办公'), '/uploads/product_20_epson_l3251.png', 1),

-- 3. 摄影摄像
('Sony A7M4', '全画幅微单相机，3300万像素，4K 60p', 16999.00, 20, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_21_sony_a7m4.png', 1),
('Canon EOS R6 Mark II', '全画幅专微，40张/秒连拍', 15999.00, 25, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_22_canon_eosr6.png', 1),
('Nikon Z f', '复古全画幅微单，颜值天花板', 13799.00, 15, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_23_nikon_zf.png', 1),
('DJI Mavic 3 Pro', '哈苏三摄，旗舰影像航拍无人机', 13888.00, 30, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_24_dji_mavic3.png', 1),
('GoPro HERO12 Black', '运动相机，5.3K视频，超强防抖', 2998.00, 100, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_25_gopro_hero12.png', 1),
('Insta360 X4', '8K全景运动相机，AI剪辑', 3499.00, 80, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_26_insta360_x4.png', 1),
('Fujifilm X100VI', '旁轴数码相机，4020万像素，复古设计', 11390.00, 10, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_27_fujifilm_x100vi.png', 1),
('Sigma 24-70mm F2.8 II', '全画幅标准变焦镜头，二代升级', 7999.00, 40, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_28_sigma_2470.png', 1),
('Sony FE 70-200mm GM II', '大三元长焦镜头，轻量化设计', 18999.00, 15, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_29_sony_70200gm.png', 1),
('DJI Osmo Pocket 3', '一英寸云台相机，4K 120fps', 3499.00, 120, (SELECT id FROM categories WHERE name='摄影摄像'), '/uploads/product_30_dji_pocket3.png', 1),

-- 4. 数码配件
('Anker 氮化镓充电器 65W', '三口快充，小巧便携', 169.00, 300, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_31_anker_charger.png', 1),
('Apple MagSafe 充电器', '磁吸无线充电，最高15W', 329.00, 200, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_32_magsafe.png', 1),
('小米移动电源3', '20000mAh，USB-C双向快充', 149.00, 500, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_33_xiaomi_powerbank.png', 1),
('绿联 Type-C 扩展坞', '五合一，HDMI 4K，USB 3.0', 129.00, 250, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_34_ugreen_hub.png', 1),
('SanDisk 1TB 移动硬盘', 'E61固态硬盘，三防设计，1050MB/s', 699.00, 150, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_35_sandisk_ssd.png', 1),
('Apple Pencil (USB-C)', '像素级精准度，磁力吸附', 649.00, 100, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_36_apple_pencil.png', 1),
('Logitech G29 方向盘', '赛车游戏模拟器，力反馈', 1999.00, 40, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_37_logitech_g29.png', 1),
('倍思 氮化镓插排', '65W快充，交直流一体', 199.00, 180, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_38_baseus_power.png', 1),
('品胜 数据线 3A快充', 'Type-C快充线，编织线身，1米', 29.00, 800, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_39_pisen_cable.png', 1),
('闪迪 128G 内存卡', 'A2高速，适用Switch/无人机', 99.00, 400, (SELECT id FROM categories WHERE name='数码配件'), '/uploads/product_40_sandisk_sd.png', 1),

-- 5. 智能家居
('小米扫地机器人', '扫拖一体，激光导航，智能规划', 1499.00, 80, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_41_xiaomi_robot.png', 1),
('小爱音箱 Pro', 'HiFi音质，红外遥控，DTS调音', 299.00, 150, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_42_xiaoai_speaker.png', 1),
('飞利浦 Hue 智能灯泡', '1600万色，APP控制，音乐律动', 399.00, 100, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_43_philips_hue.png', 1),
('小米智能门锁 1S', '指纹/密码/NFC开锁，此外还有电子门铃', 1299.00, 60, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_44_xiaomi_lock.png', 1),
('萤石 C6C 摄像头', '360度全景监控，夜视，双向通话', 199.00, 200, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_45_ezviz_camera.png', 1),
('戴森 V12 吸尘器', '激光探测，轻量设计，强劲吸力', 4499.00, 40, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_46_dyson_v12.png', 1),
('石头扫地机器人 G10S', '自清洁基站，自动集尘，自动补水', 3999.00, 45, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_47_roborock_g10s.png', 1),
('米家空气净化器 4', '除甲醛，除异味，低噪设计', 899.00, 90, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_48_mijia_air.png', 1),
('天猫精灵 X5', '高保真音质，智能家居控制', 249.00, 130, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_49_tmall_genie.png', 1),
('绿米 Aqara 窗帘电机', '智能开合，静音设计，支持HomeKit', 599.00, 70, (SELECT id FROM categories WHERE name='智能家居'), '/uploads/product_50_aqara_curtain.png', 1),

-- 6. 影音娱乐
('Sony WH-1000XM5', '头戴式降噪耳机，双芯驱动，30h续航', 2499.00, 80, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_51_sony_xm5.png', 1),
('AirPods Pro 2', '主动降噪，通透模式，USB-C版', 1899.00, 150, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_52_airpods_pro2.png', 1),
('Bose QC Ultra', '消噪耳塞，沉浸空间音频', 2299.00, 70, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_53_bose_qc.png', 1),
('Marshall Acton III', '复古蓝牙音箱，经典摇滚风', 2199.00, 60, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_54_marshall_acton.png', 1),
('JBL FLIP 6', '便携蓝牙音箱，防水防尘，重低音', 899.00, 100, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_55_jbl_flip6.png', 1),
('Meta Quest 3', '混合现实头显，4K+无限屏', 3999.00, 20, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_56_meta_quest3.png', 1),
('Sony PlayStation 5', '次世代游戏主机，光追，8K输出', 3599.00, 60, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_57_ps5.png', 1),
('Nintendo Switch OLED', '掌上游戏机，彩色款式，7英寸屏幕', 1999.00, 120, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_58_switch_oled.png', 1),
('XGIMI 极米 H6 Pro', '4K投影仪，光学变焦，哈曼卡顿音响', 5999.00, 25, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_59_xgimi_h6pro.png', 1),
('Sennheiser HD 660S2', '开放式HiFi耳机，发烧级音质', 3999.00, 15, (SELECT id FROM categories WHERE name='影音娱乐'), '/uploads/product_60_sennheiser_hd660.png', 1);
