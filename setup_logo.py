import os
import sys
from PIL import Image

def resize_and_save(img, size, path):
    resized_img = img.resize((size, size), Image.Resampling.LANCZOS)
    resized_img.save(path, format="PNG")
    print(f"✅ Saved {path} ({size}x{size})")

def setup_logo(source_image_path):
    if not os.path.exists(source_image_path):
        print(f"❌ Error: '{source_image_path}' not found.")
        print("Please upload your image to the file explorer and try again.")
        sys.exit(1)

    print(f"Processing logo: {source_image_path}...")
    try:
        img = Image.open(source_image_path).convert("RGBA")
    except Exception as e:
        print(f"❌ Error opening image: {e}")
        sys.exit(1)

    # 1. Generate Mipmap Icons (Legacy & Round)
    mipmaps = {
        "mdpi": 48,
        "hdpi": 72,
        "xhdpi": 96,
        "xxhdpi": 144,
        "xxxhdpi": 192
    }

    base_res_path = "app/src/main/res"

    for density, size in mipmaps.items():
        folder_path = os.path.join(base_res_path, f"mipmap-{density}")
        os.makedirs(folder_path, exist_ok=True)
        
        # Standard Icon
        resize_and_save(img, size, os.path.join(folder_path, "ic_launcher.png"))
        # Round Icon
        resize_and_save(img, size, os.path.join(folder_path, "ic_launcher_round.png"))
        
        # Remove old webp files to avoid conflicts
        old_webp = os.path.join(folder_path, "ic_launcher.webp")
        old_round_webp = os.path.join(folder_path, "ic_launcher_round.webp")
        if os.path.exists(old_webp): os.remove(old_webp)
        if os.path.exists(old_round_webp): os.remove(old_round_webp)

    # 2. Save a copy to drawable for in-app UI usage (App Header & Splash)
    drawable_path = os.path.join(base_res_path, "drawable")
    os.makedirs(drawable_path, exist_ok=True)
    app_logo_path = os.path.join(drawable_path, "app_logo.png")
    
    # Save a high-res version for the UI
    resize_and_save(img, 512, app_logo_path)
    
    # Remove temporary XML placeholder if it exists
    old_xml = os.path.join(drawable_path, "app_logo.xml")
    if os.path.exists(old_xml): os.remove(old_xml)

    # 3. Update Adaptive Icon Foreground
    resize_and_save(img, 108, os.path.join(drawable_path, "ic_launcher_foreground.png"))
    old_fg_xml = os.path.join(drawable_path, "ic_launcher_foreground.xml")
    if os.path.exists(old_fg_xml): os.remove(old_fg_xml)

    print("\n🎉 Logo successfully processed and applied to all mipmap densities!")

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python setup_logo.py <path_to_logo_image>")
    else:
        setup_logo(sys.argv[1])
