import sys
import io

# Force UTF-8 stdout
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

timestamp = "'2026-01-21 12:00:00'"

categories = [
    (1, '手机通讯', '智能手机、老人机、对讲机'),
    (2, '电脑办公', '笔记本、台式机、平板电脑、外设'),
    (3, '摄影摄像', '相机、镜头、无人机、摄像机'),
    (4, '数码配件', '数据线、充电器、移动电源'),
    (5, '智能家居', '智能音箱、监控、智能家电'),
    (6, '影音娱乐', '耳机、音响、播放器')
]

products = [
    # 1. 手机通讯
    ('iPhone 15 Pro Max', '苹果旗舰手机，A17 Pro芯片，5倍光学变焦', 9999.00, 100, 1, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/iphone-15-pro-max-natural-titanium-select-202309?wid=800&hei=800&fmt=jpeg&qlt=90', 1),
    ('Huawei Mate 60 Pro', '华为旗舰，卫星通话，玄武架构', 6999.00, 50, 1, 'https://img14.360buyimg.com/n0/jfs/t1/156908/36/40608/60835/6618e001F62a04870/8a3915876353386e.jpg', 1),
    ('Xiaomi 14 Ultra', '徕卡光学全焦段四摄，第三代骁龙8', 6499.00, 80, 1, 'https://cdn.cnbj1.fds.api.mi-img.com/product-images/xiaomi14ultra/black.png', 1),
    ('Samsung Galaxy S24 Ultra', 'AI手机，钛金属边框，S Pen', 9699.00, 60, 1, 'https://images.samsung.com/is/image/samsung/p6pim/cn/2401/gallery/cn-galaxy-s24-s928-sm-s9280ztiqtc-thumb-539294248', 1),
    ('OPPO Find X7 Ultra', '双潜望四主摄，哈苏大师影像', 5999.00, 70, 1, 'https://image.oppo.com/content/dam/oppo/common/mkt/v2-2/find-x7-ultra-cn/navigation/Find-X7-Ultra-navigation-black-v2.png', 1),
    ('vivo X100 Pro', '蔡司APO超级长焦，天玑9300', 4999.00, 90, 1, 'https://wwwstatic.vivo.com.cn/vivoportal/files/image/vivoglobal/20231113/f51076b66e133c942918856193355556.png', 1),
    ('Honor Magic6 Pro', '单反级鹰眼相机，荣耀巨犀玻璃', 5699.00, 65, 1, 'https://www.hihonor.com/resource/images/2024/01/pmp_2024011017361517408795908083893.png', 1),
    ('Redmi K70 Pro', '第三代骁龙8，2K中国屏', 3299.00, 150, 1, 'https://cdn.cnbj1.fds.api.mi-img.com/product-images/redmik70pro/black.png', 1),
    ('OnePlus 12', '十年旗舰超越之作，2K东方屏', 4299.00, 85, 1, 'https://image01.oneplus.cn/shop/202312/01/9f7e522971239853965d54a205565383.png', 1),
    ('Nokia 3210 4G', '经典复刻，4G全网通，超长待机', 399.00, 200, 1, 'https://img14.360buyimg.com/n0/jfs/t1/231644/14/17700/69027/663c6c0cF9d60921a/6aa934440263309a.jpg', 1),

    # 2. 电脑办公
    ('MacBook Pro 14', 'M3 Pro芯片，深空黑色，18GB+512GB', 16999.00, 30, 2, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/mbp14-spaceblack-select-202310?wid=900&hei=820&fmt=jpeg&qlt=90', 1),
    ('Lenovo ThinkPad X1 Carbon', '商务旗舰，超轻薄碳纤维，酷睿Ultra7', 14999.00, 25, 2, 'https://p2.lefile.cn/product/adminweb/2024/01/15/8e1f0e8a-8e8e-4b8a-9b8a-8e8a8e8a8e8a.jpg', 1),
    ('Dell XPS 13', '无边框设计，3.5K OLED触控屏', 12999.00, 40, 2, 'https://i.dell.com/is/image/DellContent/content/dam/ss2/product-images/dell-client-products/notebooks/xps-notebooks/xps-13-9340/media-gallery/touch/silver/notebook-xps-13-9340-t-sl-gallery-1.psd?fmt=png-alpha&pscan=auto&scl=1&hei=402&wid=536&qlt=100,1&resMode=sharp2&size=536,402&chrss=full', 1),
    ('HP OMEN 暗影精灵 10', 'i9-14900HX，RTX4060，240Hz电竞屏', 8999.00, 55, 2, 'https://ssl-product-images.www8-hp.com/digmedialib/prodimg/lowres/c08492061.png', 1),
    ('ASUS ROG 枪神 8', 'i9-14900HX，RTX4070，星云屏', 12999.00, 45, 2, 'https://dlcdnwebimgs.asus.com.cn/gain/D3D3D3D3-D3D3-D3D3-D3D3-D3D3D3D3D3D3/w800', 1),
    ('iPad Pro 11', 'M4芯片，超薄机身，OLED显示屏', 7999.00, 80, 2, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/ipad-pro-model-select-gallery-2-202405?wid=5120&hei=2880&fmt=p-jpg&qlt=95&.v=1713935759905', 1),
    ('Microsoft Surface Pro 9', '二合一平板电脑，120Hz高刷屏', 8688.00, 35, 2, 'https://img-prod-cms-rt-microsoft-com.akamaized.net/cms/api/am/imageFileData/RW16Tj4?ver=4c0c&q=90&m=6&h=705&w=1253&b=%23FFFFFFFF&f=jpg&o=f&p=140&aim=true', 1),
    ('Logitech MX Master 3S', '无线蓝牙鼠标，人体工学，8000 DPI', 899.00, 120, 2, 'https://resource.logitech.com/w_692,c_lpad,ar_4:3,q_auto,f_auto,dpr_1.0/d_transparent.gif/content/dam/logitech/en/products/mice/mx-master-3s/gallery/mx-master-3s-mouse-top-view-graphite.png?v=1', 1),
    ('Keychron K2 Pro', '机械键盘，无线蓝牙双模，热插拔', 498.00, 90, 2, 'https://cdn.shopify.com/s/files/1/0059/0630/1017/products/Keychron-K2-Pro-QMK-VIA-Wireless-Mechanical-Keyboard-for-Mac-Windows-Linux-RGB-Backlight-Gateron-G-Pro-Switch-Red_1800x1800.jpg?v=1664183783', 1),
    ('Epson L3251', '墨仓式打印机，无线打印，微信打印', 999.00, 60, 2, 'https://my-live-01.slatic.net/p/d9d9d9d9d9d9d9d9d9d9d9d9d9d9d9d9.jpg', 1),

    # 3. 摄影摄像
    ('Sony A7M4', '全画幅微单相机，3300万像素，4K 60p', 16999.00, 20, 3, 'https://www.sonystyle.com.cn/content/dam/sonystyle/products/ilc/e-mount/ilce-7m4/feature/ilce_7m4_b_a_34.jpg', 1),
    ('Canon EOS R6 Mark II', '全画幅专微，40张/秒连拍', 15999.00, 25, 3, 'https://www.canon.com.cn/product/r6mk2/img/kv_pc.jpg', 1),
    ('Nikon Z f', '复古全画幅微单，颜值天花板', 13799.00, 15, 3, 'https://www.nikon.com.cn/upload/Kv/2023/Zf/Zf_kv_pc.jpg', 1),
    ('DJI Mavic 3 Pro', '哈苏三摄，旗舰影像航拍无人机', 13888.00, 30, 3, 'https://dji-official-apsoutheast-1.oss-ap-southeast-1.aliyuncs.com/cms/uploads/04ddcf681561f92e0717208757045b37.png', 1),
    ('GoPro HERO12 Black', '运动相机，5.3K视频，超强防抖', 2998.00, 100, 3, 'https://gopro.com/resources/img/products/cameras/hero12-black/gallery/hero12-black-gallery-1.jpg', 1),
    ('Insta360 X4', '8K全景运动相机，AI剪辑', 3499.00, 80, 3, 'https://res.insta360.com/static/29848e42b821481a566580556684784a/X4-PC.png', 1),
    ('Fujifilm X100VI', '旁轴数码相机，4020万像素，复古设计', 11390.00, 10, 3, 'https://fujifilm-x.com/global/products/cameras/x100vi/img/index/kv_pc.jpg', 1),
    ('Sigma 24-70mm F2.8 II', '全画幅标准变焦镜头，二代升级', 7999.00, 40, 3, 'https://www.sigma-global.com/common/lenses/a024_24_70_2.8_ii/img/top.jpg', 1),
    ('Sony FE 70-200mm GM II', '大三元长焦镜头，轻量化设计', 18999.00, 15, 3, 'https://www.sonystyle.com.cn/content/dam/sonystyle/products/lenses/e-mount/sel70200gm2/feature/sel70200gm2_a_01.jpg', 1),
    ('DJI Osmo Pocket 3', '一英寸云台相机，4K 120fps', 3499.00, 120, 3, 'https://dji-official-apsoutheast-1.oss-ap-southeast-1.aliyuncs.com/cms/uploads/2f5b6b1b7c8f4b0d9e8d1a1c1d1e1f1g.png', 1),

    # 4. 数码配件
    ('Anker 氮化镓充电器 65W', '三口快充，小巧便携', 169.00, 300, 4, 'https://m.media-amazon.com/images/I/61+-b+H8r+L._AC_SX679_.jpg', 1),
    ('Apple MagSafe 充电器', '磁吸无线充电，最高15W', 329.00, 200, 4, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/MHXH3?wid=1144&hei=1144&fmt=jpeg&qlt=95&.v=1666798886366', 1),
    ('小米移动电源3', '20000mAh，USB-C双向快充', 149.00, 500, 4, 'https://cdn.cnbj1.fds.api.mi-img.com/mi-mall/459c5d179603091c53326177405d436a.jpg', 1),
    ('绿联 Type-C 扩展坞', '五合一，HDMI 4K，USB 3.0', 129.00, 250, 4, 'https://img14.360buyimg.com/n0/jfs/t1/168853/24/25526/59846/61974d6eE030132a2/a42696016839356d.jpg', 1),
    ('SanDisk 1TB 移动硬盘', 'E61固态硬盘，三防设计，1050MB/s', 699.00, 150, 4, 'https://m.media-amazon.com/images/I/7120GgUKj3L._AC_SX679_.jpg', 1),
    ('Apple Pencil (USB-C)', '像素级精准度，磁力吸附', 649.00, 100, 4, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/MUWA3?wid=1144&hei=1144&fmt=jpeg&qlt=95&.v=1695229272332', 1),
    ('Logitech G29 方向盘', '赛车游戏模拟器，力反馈', 1999.00, 40, 4, 'https://resource.logitechg.com/w_692,c_lpad,ar_4:3,q_auto,f_auto,dpr_1.0/d_transparent.gif/content/dam/gaming/en/products/g923-and-g29/g923-g29-gallery-1.png?v=1', 1),
    ('倍思 氮化镓插排', '65W快充，交直流一体', 199.00, 180, 4, 'https://img14.360buyimg.com/n0/jfs/t1/192251/14/19972/72685/612f0b78Eefdb89c9/b63c76c5f0b8109d.jpg', 1),
    ('品胜 数据线 3A快充', 'Type-C快充线，编织线身，1米', 29.00, 800, 4, 'https://img14.360buyimg.com/n0/jfs/t1/178129/30/1247/103175/60868f00E4f877f86/0e2f5b8c9d0d3f82.jpg', 1),
    ('闪迪 128G 内存卡', 'A2高速，适用Switch/无人机', 99.00, 400, 4, 'https://img14.360buyimg.com/n0/jfs/t1/181467/20/19087/84407/6114e9f9Eabc51307/1d0a0b2734015690.jpg', 1),

    # 5. 智能家居
    ('小米扫地机器人', '扫拖一体，激光导航，智能规划', 1499.00, 80, 5, 'https://cdn.cnbj0.fds.api.mi-img.com/b2c-mimall-media/1e58249673943486e927d6e665324505.jpg', 1),
    ('小爱音箱 Pro', 'HiFi音质，红外遥控，DTS调音', 299.00, 150, 5, 'https://cdn.cnbj1.fds.api.mi-img.com/mi-mall/476e4c489b53177654a9b92209675231.jpg', 1),
    ('飞利浦 Hue 智能灯泡', '1600万色，APP控制，音乐律动', 399.00, 100, 5, 'https://ww1.prweb.com/prfiles/2012/10/29/10188057/HUE-bulb_lo.jpg', 1),
    ('小米智能门锁 1S', '指纹/密码/NFC开锁，此外还有电子门铃', 1299.00, 60, 5, 'https://cdn.cnbj1.fds.api.mi-img.com/mi-mall/c990b76540c94444585145719326987c.jpg', 1),
    ('萤石 C6C 摄像头', '360度全景监控，夜视，双向通话', 199.00, 200, 5, 'https://img14.360buyimg.com/n0/jfs/t1/170390/34/13606/72449/605ad98aE903f0b24/c4e0b04515545d94.jpg', 1),
    ('戴森 V12 吸尘器', '激光探测，轻量设计，强劲吸力', 4499.00, 40, 5, 'https://dyson-h.assetsadobe2.com/is/image/content/dam/dyson/leanr-more/products/vacuums/cordless-vacuums/v12/v12-detect-slim-absolute-gold.jpg?scl=1&fmt=png-alpha', 1),
    ('石头扫地机器人 G10S', '自清洁基站，自动集尘，自动补水', 3999.00, 45, 5, 'https://img14.360buyimg.com/n0/jfs/t1/100063/8/23572/108079/623c21c6E4b6113b2/97467c6981886128.jpg', 1),
    ('米家空气净化器 4', '除甲醛，除异味，低噪设计', 899.00, 90, 5, 'https://cdn.cnbj1.fds.api.mi-img.com/mi-mall/881e138865660682bbd7426d1d49726d.jpg', 1),
    ('天猫精灵 X5', '高保真音质，智能家居控制', 249.00, 130, 5, 'https://img.alicdn.com/imgextra/i2/2206686532409/O1CN01eJk2J11TfMnL2e9gG_!!2206686532409.jpg', 1),
    ('绿米 Aqara 窗帘电机', '智能开合，静音设计，支持HomeKit', 599.00, 70, 5, 'https://img14.360buyimg.com/n0/jfs/t1/166663/7/24250/25390/61a5e173E1f993540/4f6d4b967988360d.jpg', 1),

    # 6. 影音娱乐
    ('Sony WH-1000XM5', '头戴式降噪耳机，双芯驱动，30h续航', 2499.00, 80, 6, 'https://www.sonystyle.com.cn/content/dam/sonystyle/products/headphone/wh-1000xm5/feature/wh_1000xm5_a_01.jpg', 1),
    ('AirPods Pro 2', '主动降噪，通透模式，USB-C版', 1899.00, 150, 6, 'https://store.storeimages.cdn-apple.com/8756/as-images.apple.com/is/MTJV3?wid=1144&hei=1144&fmt=jpeg&qlt=95&.v=1694014871985', 1),
    ('Bose QC Ultra', '消噪耳塞，沉浸空间音频', 2299.00, 70, 6, 'https://assets.bose.com/content/dam/Bose_DAM/Web/consumer_electronics/global/products/headphones/qc_ultra_earbuds/product_silo_images/QC_Ultra_Earbuds_Black_Front.png/jcr:content/renditions/cq5dam.web.600.600.png', 1),
    ('Marshall Acton III', '复古蓝牙音箱，经典摇滚风', 2199.00, 60, 6, 'https://www.marshallheadphones.com/on/demandware.static/-/Sites-zs-master-catalog/default/dw12a80630/images/marshall/speakers/acton-iii/black/high-res/pos-marshall-acton-iii-black-01.png', 1),
    ('JBL FLIP 6', '便携蓝牙音箱，防水防尘，重低音', 899.00, 100, 6, 'https://www.jbl.com/dw/image/v2/AAUJ_PRD/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw069df26b/JBL_Flip6_Black_Front_1605x1605px.png?sw=535&sh=535&sm=fit&sfrm=png', 1),
    ('Meta Quest 3', '混合现实头显，4K+无限屏', 3999.00, 20, 6, 'https://scontent.fcgh13-1.fna.fbcdn.net/v/t39.2365-6/386826602_840730607632943_3271424641885626084_n.jpg?_nc_cat=106&ccb=1-7&_nc_sid=5f2048&_nc_ohc=8x263309a-wAX-63-9-&_nc_ht=scontent.fcgh13-1.fna&oh=00_AfC-63-9-&oe=6563-9-', 1),
    ('Sony PlayStation 5', '次世代游戏主机，光追，8K输出', 3599.00, 60, 6, 'https://gmedia.playstation.com/is/image/SIEPDC/ps5-product-thumbnail-01-en-14sep21?$facebook$', 1),
    ('Nintendo Switch OLED', '掌上游戏机，彩色款式，7英寸屏幕', 1999.00, 120, 6, 'https://assets.nintendo.com/image/upload/f_auto/q_auto/c_fill,w_800/ncom/en_US/switch/site-design-update/hardware/switch/oled-model/gallery/neon/01', 1),
    ('XGIMI 极米 H6 Pro', '4K投影仪，光学变焦，哈曼卡顿音响', 5999.00, 25, 6, 'https://img14.360buyimg.com/n0/jfs/t1/157053/38/36109/96387/650d32e5F62a04870/96387.jpg', 1),
    ('Sennheiser HD 660S2', '开放式HiFi耳机，发烧级音质', 3999.00, 15, 6, 'https://assets.sennheiser.com/img/32189/product_detail_x2_desktop_HD_660S2_Sennheiser-Product-Shot-Front.jpg', 1)
]

# Generate Categories SQL
print("LOCK TABLES `categories` WRITE;")
print("/*!40000 ALTER TABLE `categories` DISABLE KEYS */;")
cat_values = []
for c in categories:
    cat_values.append(f"({c[0]},'{c[1]}','{c[2]}',{timestamp},{timestamp})")
print(f"INSERT INTO `categories` VALUES {','.join(cat_values)};")
print("/*!40000 ALTER TABLE `categories` ENABLE KEYS */;")
print("UNLOCK TABLES;")

print("")

# Generate Products SQL
print("LOCK TABLES `products` WRITE;")
print("/*!40000 ALTER TABLE `products` DISABLE KEYS */;")
prod_values = []
id_counter = 1
for p in products:
    # id, name, description, price, stock, category_id, image_url, status, created_at, updated_at
    prod_values.append(f"({id_counter},'{p[0]}','{p[1]}',{p[2]},{p[3]},{p[4]},'{p[5]}',{p[6]},{timestamp},{timestamp})")
    id_counter += 1
print(f"INSERT INTO `products` VALUES {','.join(prod_values)};")
print("/*!40000 ALTER TABLE `products` ENABLE KEYS */;")
print("UNLOCK TABLES;")
