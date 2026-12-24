// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "AwakeShared",
    platforms: [
        .iOS(.v16),
        .macOS(.v13)
    ],
    products: [
        .library(
            name: "AwakeShared",
            targets: ["AwakeShared"]
        )
    ],
    targets: [
        .target(
            name: "AwakeShared"
        ),
        .testTarget(
            name: "AwakeSharedTests",
            dependencies: ["AwakeShared"]
        )
    ]
)
