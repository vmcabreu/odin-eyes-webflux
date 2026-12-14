from PIL import Image, ImageDraw

src = r'C:\Users\victo\.cursor\projects\g-Videos-Proyectos\assets\PC___Computer_-_Final_Fantasy_XVI_-_Miscellaneous_-c6bf9b1e-4f0c-469c-b178-9f0347f8481a.png'
im = Image.open(src).convert('RGBA')
# draw grid every 50px
ov = im.copy()
d = ImageDraw.Draw(ov)
w, h = ov.size
for x in range(0, w, 50):
    d.line([(x, 0), (x, h)], fill=(0, 255, 255, 120))
    d.text((x + 2, 2), str(x), fill=(0, 255, 255, 200))
for y in range(0, h, 50):
    d.line([(0, y), (w, y)], fill=(255, 0, 255, 120))
    d.text((2, y + 2), str(y), fill=(255, 0, 255, 200))
ov.save(r'g:\Videos\Proyectos\webflux-demo\frontend\public\media\ff\sheets\markers-grid.png')
print(w, h)
