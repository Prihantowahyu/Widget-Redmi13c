# Membuat salinan widget.xml untuk tiap ukuran. Jalankan ulang setiap kali widget.xml diubah:
#   python3 tools/buat_layout.py
import pathlib, re

LAYOUT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/res/layout"
SUMBER = (LAYOUT / "widget.xml").read_text(encoding="utf-8")

for persen in (110, 120, 130, 140):
    def kali(m):
        nilai = round(float(m[1]) * persen / 100, 2)
        return f'="{nilai:g}{m[2]}"'
    hasil = re.sub(r'="(\d+(?:\.\d+)?)(dp|sp)"', kali, SUMBER)
    (LAYOUT / f"widget_s{persen}.xml").write_text(hasil, encoding="utf-8")
