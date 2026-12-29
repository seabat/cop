import AppKit
// 透過情報を外してPNGを上書き保存する。使い方: swift flatten_png.swift <png>
let p = CommandLine.arguments[1]
let i = NSBitmapImageRep(data: try! Data(contentsOf: URL(fileURLWithPath: p)))!.cgImage!
let c = CGContext(data: nil, width: i.width, height: i.height, bitsPerComponent: 8, bytesPerRow: 0, space: CGColorSpace(name: CGColorSpace.sRGB)!, bitmapInfo: CGImageAlphaInfo.noneSkipLast.rawValue)!
c.draw(i, in: CGRect(x: 0, y: 0, width: i.width, height: i.height))
try! NSBitmapImageRep(cgImage: c.makeImage()!).representation(using: .png, properties: [:])!.write(to: URL(fileURLWithPath: p))
