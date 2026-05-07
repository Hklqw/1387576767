"""
Generate product placeholder images for all 60 products.
Creates attractive gradient images with product names and category labels.
"""
from PIL import Image, ImageDraw, ImageFont
import os
import math

UPLOAD_DIR = os.path.join(os.path.dirname(__file__), "online-mall", "backend", "uploads")
os.makedirs(UPLOAD_DIR, exist_ok=True)

# Category color schemes (gradient start, gradient end, accent)
CATEGORY_COLORS = {
    "手机通讯": [(41, 128, 185), (52, 152, 219), (255, 255, 255)],
    "电脑办公": [(44, 62, 80), (52, 73, 94), (255, 255, 255)],
    "摄影摄像": [(142, 68, 173), (155, 89, 182), (255, 255, 255)],
    "数码配件": [(39, 174, 96), (46, 204, 113), (255, 255, 255)],
    "智能家居": [(230, 126, 34), (243, 156, 18), (255, 255, 255)],
    "影音娱乐": [(192, 57, 43), (231, 76, 60), (255, 255, 255)],
}

# Product icon symbols (unicode)
CATEGORY_ICONS = {
    "手机通讯": "📱",
    "电脑办公": "💻",
    "摄影摄像": "📷",
    "数码配件": "🔌",
    "智能家居": "🏠",
    "影音娱乐": "🎧",
}

PRODUCTS = [
    # 手机通讯
    ("product_01_iphone15promax", "iPhone 15 Pro Max", "手机通讯"),
    ("product_02_huawei_mate60", "Huawei Mate 60 Pro", "手机通讯"),
    ("product_03_xiaomi14ultra", "Xiaomi 14 Ultra", "手机通讯"),
    ("product_04_samsung_s24ultra", "Samsung Galaxy S24 Ultra", "手机通讯"),
    ("product_05_oppo_findx7", "OPPO Find X7 Ultra", "手机通讯"),
    ("product_06_vivo_x100pro", "vivo X100 Pro", "手机通讯"),
    ("product_07_honor_magic6", "Honor Magic6 Pro", "手机通讯"),
    ("product_08_redmi_k70pro", "Redmi K70 Pro", "手机通讯"),
    ("product_09_oneplus12", "OnePlus 12", "手机通讯"),
    ("product_10_nokia3210", "Nokia 3210 4G", "手机通讯"),
    # 电脑办公
    ("product_11_macbookpro14", "MacBook Pro 14", "电脑办公"),
    ("product_12_thinkpad_x1", "ThinkPad X1 Carbon", "电脑办公"),
    ("product_13_dell_xps13", "Dell XPS 13", "电脑办公"),
    ("product_14_hp_omen", "HP OMEN 暗影精灵 10", "电脑办公"),
    ("product_15_asus_rog", "ASUS ROG 枪神 8", "电脑办公"),
    ("product_16_ipadpro11", "iPad Pro 11", "电脑办公"),
    ("product_17_surface_pro9", "Surface Pro 9", "电脑办公"),
    ("product_18_mx_master3s", "MX Master 3S", "电脑办公"),
    ("product_19_keychron_k2", "Keychron K2 Pro", "电脑办公"),
    ("product_20_epson_l3251", "Epson L3251", "电脑办公"),
    # 摄影摄像
    ("product_21_sony_a7m4", "Sony A7M4", "摄影摄像"),
    ("product_22_canon_eosr6", "Canon EOS R6 II", "摄影摄像"),
    ("product_23_nikon_zf", "Nikon Z f", "摄影摄像"),
    ("product_24_dji_mavic3", "DJI Mavic 3 Pro", "摄影摄像"),
    ("product_25_gopro_hero12", "GoPro HERO12", "摄影摄像"),
    ("product_26_insta360_x4", "Insta360 X4", "摄影摄像"),
    ("product_27_fujifilm_x100vi", "Fujifilm X100VI", "摄影摄像"),
    ("product_28_sigma_2470", "Sigma 24-70mm", "摄影摄像"),
    ("product_29_sony_70200gm", "Sony 70-200 GM II", "摄影摄像"),
    ("product_30_dji_pocket3", "DJI Osmo Pocket 3", "摄影摄像"),
    # 数码配件
    ("product_31_anker_charger", "Anker 充电器 65W", "数码配件"),
    ("product_32_magsafe", "MagSafe 充电器", "数码配件"),
    ("product_33_xiaomi_powerbank", "小米移动电源3", "数码配件"),
    ("product_34_ugreen_hub", "绿联 扩展坞", "数码配件"),
    ("product_35_sandisk_ssd", "SanDisk 1TB SSD", "数码配件"),
    ("product_36_apple_pencil", "Apple Pencil", "数码配件"),
    ("product_37_logitech_g29", "Logitech G29", "数码配件"),
    ("product_38_baseus_power", "倍思 氮化镓插排", "数码配件"),
    ("product_39_pisen_cable", "品胜 数据线", "数码配件"),
    ("product_40_sandisk_sd", "闪迪 128G 内存卡", "数码配件"),
    # 智能家居
    ("product_41_xiaomi_robot", "小米扫地机器人", "智能家居"),
    ("product_42_xiaoai_speaker", "小爱音箱 Pro", "智能家居"),
    ("product_43_philips_hue", "飞利浦 Hue 灯泡", "智能家居"),
    ("product_44_xiaomi_lock", "小米智能门锁", "智能家居"),
    ("product_45_ezviz_camera", "萤石 C6C 摄像头", "智能家居"),
    ("product_46_dyson_v12", "戴森 V12 吸尘器", "智能家居"),
    ("product_47_roborock_g10s", "石头 G10S", "智能家居"),
    ("product_48_mijia_air", "米家空气净化器", "智能家居"),
    ("product_49_tmall_genie", "天猫精灵 X5", "智能家居"),
    ("product_50_aqara_curtain", "绿米 窗帘电机", "智能家居"),
    # 影音娱乐
    ("product_51_sony_xm5", "Sony WH-1000XM5", "影音娱乐"),
    ("product_52_airpods_pro2", "AirPods Pro 2", "影音娱乐"),
    ("product_53_bose_qc", "Bose QC Ultra", "影音娱乐"),
    ("product_54_marshall_acton", "Marshall Acton III", "影音娱乐"),
    ("product_55_jbl_flip6", "JBL FLIP 6", "影音娱乐"),
    ("product_56_meta_quest3", "Meta Quest 3", "影音娱乐"),
    ("product_57_ps5", "PlayStation 5", "影音娱乐"),
    ("product_58_switch_oled", "Switch OLED", "影音娱乐"),
    ("product_59_xgimi_h6pro", "极米 H6 Pro", "影音娱乐"),
    ("product_60_sennheiser_hd660", "Sennheiser HD660S2", "影音娱乐"),
]


def create_gradient(draw, width, height, color1, color2):
    """Create a diagonal gradient background."""
    for y in range(height):
        for x in range(width):
            # Diagonal gradient
            ratio = (x / width * 0.5 + y / height * 0.5)
            r = int(color1[0] * (1 - ratio) + color2[0] * ratio)
            g = int(color1[1] * (1 - ratio) + color2[1] * ratio)
            b = int(color1[2] * (1 - ratio) + color2[2] * ratio)
            draw.point((x, y), fill=(r, g, b))


def create_product_image(filename, product_name, category):
    """Create a product placeholder image with gradient background."""
    size = 800
    img = Image.new('RGB', (size, size), (255, 255, 255))
    draw = ImageDraw.Draw(img)

    colors = CATEGORY_COLORS[category]
    color1, color2, text_color = colors

    # Create gradient background
    create_gradient(draw, size, size, color1, color2)

    # Add a subtle circle/shape in the center
    center_x, center_y = size // 2, size // 2 - 30
    circle_radius = 180
    # Semi-transparent circle effect
    for r in range(circle_radius, 0, -1):
        alpha = int(40 + (circle_radius - r) * 0.3)
        shade = tuple(min(c + alpha, 255) for c in color2)
        draw.ellipse(
            [center_x - r, center_y - r, center_x + r, center_y + r],
            fill=shade
        )

    # Try to use a nice font, fallback to default
    try:
        # Try common Windows fonts
        font_large = ImageFont.truetype("msyh.ttc", 42)
        font_small = ImageFont.truetype("msyh.ttc", 28)
        font_cat = ImageFont.truetype("msyh.ttc", 24)
    except (OSError, IOError):
        try:
            font_large = ImageFont.truetype("arial.ttf", 42)
            font_small = ImageFont.truetype("arial.ttf", 28)
            font_cat = ImageFont.truetype("arial.ttf", 24)
        except (OSError, IOError):
            font_large = ImageFont.load_default()
            font_small = font_large
            font_cat = font_large

    # Draw category tag at top
    icon = CATEGORY_ICONS.get(category, "📦")
    cat_text = f"{icon} {category}"
    cat_bbox = draw.textbbox((0, 0), cat_text, font=font_cat)
    cat_w = cat_bbox[2] - cat_bbox[0]

    # Category pill background
    pill_x = (size - cat_w - 40) // 2
    pill_y = 40
    draw.rounded_rectangle(
        [pill_x, pill_y, pill_x + cat_w + 40, pill_y + 45],
        radius=22,
        fill=(255, 255, 255, 80)
    )
    draw.text(
        ((size - cat_w) // 2, pill_y + 8),
        cat_text,
        fill=(255, 255, 255),
        font=font_cat
    )

    # Draw product name in center
    # Handle long names by splitting
    words = product_name
    if len(words) > 18:
        mid = len(words) // 2
        # Find nearest space
        space_pos = words.find(' ', mid - 5)
        if space_pos == -1 or space_pos > mid + 5:
            space_pos = mid
        line1 = words[:space_pos].strip()
        line2 = words[space_pos:].strip()

        bbox1 = draw.textbbox((0, 0), line1, font=font_large)
        bbox2 = draw.textbbox((0, 0), line2, font=font_large)
        w1 = bbox1[2] - bbox1[0]
        w2 = bbox2[2] - bbox2[0]

        draw.text(((size - w1) // 2, center_y - 30), line1, fill=(255, 255, 255), font=font_large)
        draw.text(((size - w2) // 2, center_y + 25), line2, fill=(255, 255, 255), font=font_large)
    else:
        bbox = draw.textbbox((0, 0), product_name, font=font_large)
        w = bbox[2] - bbox[0]
        draw.text(((size - w) // 2, center_y - 15), product_name, fill=(255, 255, 255), font=font_large)

    # Draw decorative line
    line_y = center_y + 80
    line_w = 100
    draw.line([(size // 2 - line_w, line_y), (size // 2 + line_w, line_y)],
              fill=(255, 255, 255), width=2)

    # Draw "PRODUCT" subtitle
    sub_text = "DIGITAL PRODUCT"
    sub_bbox = draw.textbbox((0, 0), sub_text, font=font_small)
    sub_w = sub_bbox[2] - sub_bbox[0]
    draw.text(((size - sub_w) // 2, line_y + 20), sub_text,
              fill=(255, 255, 255, 180), font=font_small)

    # Add corner decorations
    corner_size = 30
    corner_color = (255, 255, 255)
    # Top-left
    draw.line([(20, 20), (20 + corner_size, 20)], fill=corner_color, width=2)
    draw.line([(20, 20), (20, 20 + corner_size)], fill=corner_color, width=2)
    # Top-right
    draw.line([(size - 20, 20), (size - 20 - corner_size, 20)], fill=corner_color, width=2)
    draw.line([(size - 20, 20), (size - 20, 20 + corner_size)], fill=corner_color, width=2)
    # Bottom-left
    draw.line([(20, size - 20), (20 + corner_size, size - 20)], fill=corner_color, width=2)
    draw.line([(20, size - 20), (20, size - 20 - corner_size)], fill=corner_color, width=2)
    # Bottom-right
    draw.line([(size - 20, size - 20), (size - 20 - corner_size, size - 20)], fill=corner_color, width=2)
    draw.line([(size - 20, size - 20), (size - 20, size - 20 - corner_size)], fill=corner_color, width=2)

    filepath = os.path.join(UPLOAD_DIR, f"{filename}.png")
    img.save(filepath, "PNG", quality=95)
    print(f"  ✅ {filename}.png - {product_name}")
    return filepath


def main():
    print(f"📁 Output directory: {UPLOAD_DIR}\n")

    current_category = ""
    for filename, name, category in PRODUCTS:
        if category != current_category:
            current_category = category
            print(f"\n📦 {category}:")
        create_product_image(filename, name, category)

    print(f"\n🎉 Done! Generated {len(PRODUCTS)} product images.")


if __name__ == "__main__":
    main()
