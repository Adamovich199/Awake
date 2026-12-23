// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "DayglassShared",
    platforms: [
        .iOS(.v16),
        .macOS(.v13)
    ],
    products: [
        .library(
            name: "DayglassShared",
            targets: ["DayglassShared"]
        )
    ],
    targets: [
        .target(
            name: "DayglassShared"
        ),
        .testTarget(
            name: "DayglassSharedTests",
            dependencies: ["DayglassShared"]
        )
    ]
)
