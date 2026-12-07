"""Uygulamanın kullandığı best.onnx'i bilgisayarda bir fotoğraf üzerinde çalıştırır.
Uygulamadaki (ve notebook'taki tepsi_analizi) mantığın aynısıdır; sonuçları
notebook çıktısıyla karşılaştırmak için kullanın.

    python araclar/onnx_kontrol.py app/src/main/assets/best.onnx tepsi.jpg
"""
import ast
import json
import sys
from pathlib import Path

import numpy as np
import onnxruntime as ort
from PIL import Image, ImageOps

THR, ORAN, BOLGE_IOU, CONF, NMS_IOU = 0.10, 0.5, 0.6, 0.05, 0.7
# Kategoriler uygulamayla aynı kaynaktan (receteler.json) okunur
_RECETE = Path(__file__).resolve().parent.parent / "app/src/main/assets/receteler.json"
KATEGORI = {s: y["kategori"] for s, y in json.loads(_RECETE.read_text(encoding="utf-8"))["yemekler"].items()}


def iou_many(b, o):
    lo = np.maximum(b[:2], o[:, :2]); hi = np.minimum(b[2:], o[:, 2:])
    inter = np.maximum(hi - lo, 0).prod(1)
    a = np.maximum(b[2:] - b[:2], 0).prod(); ao = np.maximum(o[:, 2:] - o[:, :2], 0).prod(1)
    return inter / np.maximum(a + ao - inter, 1e-9)


def main(model_yolu, foto):
    sess = ort.InferenceSession(model_yolu, providers=["CPUExecutionProvider"])
    names = ast.literal_eval(sess.get_modelmeta().custom_metadata_map["names"])
    names = [names[i] for i in range(len(names))]
    s = sess.get_inputs()[0].shape[2]

    img = ImageOps.exif_transpose(Image.open(foto)).convert("RGB")
    W, H = img.size
    r = min(s / W, s / H)
    nw, nh = round(W * r), round(H * r)
    px, py = round((s - nw) / 2 - 0.1), round((s - nh) / 2 - 0.1)
    kare = Image.new("RGB", (s, s), (114, 114, 114))
    kare.paste(img.resize((nw, nh), Image.BILINEAR), (px, py))
    x = (np.asarray(kare, dtype=np.float32) / 255).transpose(2, 0, 1)[None]

    out = sess.run(None, {sess.get_inputs()[0].name: x})[0][0]  # (4+nc, N)
    sc = out[4:]; cls = sc.argmax(0); conf = sc.max(0)
    keep = conf > CONF
    xywh, cls, conf = out[:4, keep].T, cls[keep], conf[keep]
    xyxy = np.c_[xywh[:, :2] - xywh[:, 2:] / 2, xywh[:, :2] + xywh[:, 2:] / 2]
    xyxy = (xyxy - [px, py, px, py]) / r
    xyxy = np.clip(xyxy, 0, [W, H, W, H]) / [W, H, W, H]
    order = np.argsort(-conf); sel = []; sup = np.zeros(len(order), bool)
    for a, i in enumerate(order):
        if sup[a]: continue
        sel.append(i)
        rest = order[a + 1:]
        sup[a + 1:] |= (cls[rest] == cls[i]) & (iou_many(xyxy[i], xyxy[rest]) > NMS_IOU)
    boxes, classes, scores = xyxy[sel], cls[sel], conf[sel]

    used = np.zeros(len(scores), bool)
    for j in np.argsort(-scores):
        if used[j]: continue
        same = (~used) & (iou_many(boxes[j], boxes) >= BOLGE_IOU); used |= same
        idx = np.flatnonzero(same); idx = idx[np.argsort(-scores[idx])]
        adaylar = []
        for k in idx:
            if names[classes[k]] not in [a[0] for a in adaylar]:
                adaylar.append((names[classes[k]], float(scores[k])))
        ad, skor = adaylar[0]
        if skor < THR: continue
        if ad == "diger": sonuc = "Diger (tanınamadı)"
        elif len(adaylar) > 1 and adaylar[1][0] != "diger" and adaylar[1][1] >= ORAN * skor:
            sonuc = f"Kararsız: {ad} / {adaylar[1][0]}"
        else: sonuc = ad
        print(f"{KATEGORI.get(ad, '?'):15s} | {sonuc:35s} | " + ", ".join(f"{a} {s:.2f}" for a, s in adaylar[:3]))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
