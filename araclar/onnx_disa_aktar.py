"""best.pt (YOLOv8s v2) -> best.onnx dönüşümü.

Colab'da (notebook'un sonuna yeni hücre olarak) çalıştırmak en kolayı:

    from ultralytics import YOLO
    m = YOLO("/content/drive/MyDrive/YAM/runs/yolov8s_v2_resplit/weights/best.pt")
    print(m.export(format="onnx", imgsz=640, opset=17, simplify=True))

Oluşan best.onnx dosyasını indirip app/src/main/assets/best.onnx olarak koyun.

Yerelde:  pip install ultralytics onnx onnxslim
          python araclar/onnx_disa_aktar.py yol/best.pt
"""
import shutil
import sys
from pathlib import Path

from ultralytics import YOLO

pt = Path(sys.argv[1] if len(sys.argv) > 1 else "best.pt")
onnx = Path(YOLO(str(pt)).export(format="onnx", imgsz=640, opset=17, simplify=True))
hedef = Path(__file__).resolve().parents[1] / "app" / "src" / "main" / "assets" / "best.onnx"
shutil.copy(onnx, hedef)
print("Kopyalandı:", hedef)
