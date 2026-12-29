import AppKit
// 使い方: swift build_android_icons.swift <背景png> <前景png> <単色png> <出力フォルダ> <確認画像>
let a = CommandLine.arguments
let sRGB = CGColorSpace(name: CGColorSpace.sRGB)!
func load(_ p: String) -> CGImage { NSBitmapImageRep(data: try! Data(contentsOf: URL(fileURLWithPath: p)))!.cgImage! }
func ctx(_ w: Int, _ h: Int, opaque: Bool = false) -> CGContext {
    let c = CGContext(data: nil, width: w, height: h, bitsPerComponent: 8, bytesPerRow: 0, space: sRGB,
                      bitmapInfo: (opaque ? CGImageAlphaInfo.noneSkipLast : .premultipliedLast).rawValue)!
    c.interpolationQuality = .high
    return c
}
func save(_ c: CGContext, _ p: String) {
    try! FileManager.default.createDirectory(atPath: (p as NSString).deletingLastPathComponent, withIntermediateDirectories: true)
    try! NSBitmapImageRep(cgImage: c.makeImage()!).representation(using: .png, properties: [:])!.write(to: URL(fileURLWithPath: p))
}
func write(_ p: String, _ s: String) {
    try! FileManager.default.createDirectory(atPath: (p as NSString).deletingLastPathComponent, withIntermediateDirectories: true)
    try! s.write(toFile: p, atomically: true, encoding: .utf8)
}
let bg = load(a[1]), fg = load(a[2]), out = a[4]
// 単色レイヤー：明るさを透明度に変換
let mc = ctx(1536, 1536); mc.draw(load(a[3]), in: CGRect(x: 0, y: 0, width: 1536, height: 1536))
let px = mc.data!.bindMemory(to: UInt8.self, capacity: mc.bytesPerRow * 1536)
for y in 0..<1536 { for x in 0..<1536 { let i = y * mc.bytesPerRow + x * 4; let v = px[i]; for k in 0..<4 { px[i + k] = v } } }
let mono = mc.makeImage()!
// 中央72dpを切り抜き形状つきで描く
func masked(_ c: CGContext, _ r: CGRect, _ radius: CGFloat, _ layers: [CGImage]) {
    c.saveGState()
    c.addPath(CGPath(roundedRect: r, cornerWidth: r.width * radius, cornerHeight: r.width * radius, transform: nil)); c.clip()
    for l in layers { c.draw(l, in: r.insetBy(dx: -r.width * 0.25, dy: -r.height * 0.25)) }
    c.restoreGState()
}
for (d, s) in [("mdpi", 1.0), ("hdpi", 1.5), ("xhdpi", 2.0), ("xxhdpi", 3.0), ("xxxhdpi", 4.0)] {
    let n = Int(108 * s), m = Int(48 * s)
    let full = CGRect(x: 0, y: 0, width: n, height: n)
    let b = ctx(n, n, opaque: true); b.draw(bg, in: full); save(b, "\(out)/res/mipmap-\(d)/ic_launcher_background.png")
    let f = ctx(n, n); f.draw(fg, in: full); save(f, "\(out)/res/mipmap-\(d)/ic_launcher_foreground.png")
    let o = ctx(n, n); o.draw(mono, in: full); save(o, "\(out)/res/mipmap-\(d)/ic_launcher_monochrome.png")
    // Android 7.1 以前向けの1枚絵
    let r = CGRect(x: 0, y: 0, width: m, height: m).insetBy(dx: CGFloat(m) / 24, dy: CGFloat(m) / 24)
    let l = ctx(m, m); masked(l, r, 0.2, [bg, fg]); save(l, "\(out)/res/mipmap-\(d)/ic_launcher.png")
    let q = ctx(m, m); masked(q, r, 0.5, [bg, fg]); save(q, "\(out)/res/mipmap-\(d)/ic_launcher_round.png")
}
let xml = """
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <!-- Android 13 以降のテーマアイコン用 -->
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>

"""
write("\(out)/res/mipmap-anydpi-v26/ic_launcher.xml", xml)
write("\(out)/res/mipmap-anydpi-v26/ic_launcher_round.xml", xml)
// 確認用：丸・角丸・四角・テーマアイコン、下段は小サイズ
let p = ctx(1500, 520, opaque: true); p.setFillColor(.white); p.fill(CGRect(x: 0, y: 0, width: 1500, height: 520))
for (i, rad) in [0.5, 0.28, 0.0].enumerated() {
    masked(p, CGRect(x: 30 + i * 365, y: 160, width: 330, height: 330), rad, [bg, fg])
    masked(p, CGRect(x: 30 + i * 365, y: 40, width: 96, height: 96), rad, [bg, fg])
    masked(p, CGRect(x: 160 + i * 365, y: 40, width: 48, height: 48), rad, [bg, fg])
}
for r in [CGRect(x: 1125, y: 160, width: 330, height: 330), CGRect(x: 1125, y: 40, width: 96, height: 96)] {
    p.setFillColor(CGColor(srgbRed: 0.84, green: 0.89, blue: 0.98, alpha: 1)); p.fillEllipse(in: r)
    p.saveGState(); p.addEllipse(in: r); p.clip()
    let big = r.insetBy(dx: -r.width * 0.25, dy: -r.height * 0.25)
    p.clip(to: big, mask: { let g = CGContext(data: nil, width: 1536, height: 1536, bitsPerComponent: 8, bytesPerRow: 0, space: CGColorSpaceCreateDeviceGray(), bitmapInfo: 0)!; g.draw(mono, in: CGRect(x: 0, y: 0, width: 1536, height: 1536)); return g.makeImage()! }())
    p.setFillColor(CGColor(srgbRed: 0.15, green: 0.25, blue: 0.45, alpha: 1)); p.fill(big); p.restoreGState()
}
save(p, a[5])
