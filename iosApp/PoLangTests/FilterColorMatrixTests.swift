import XCTest
@testable import PoLangCamera

final class FilterColorMatrixTests: XCTestCase {
    func testFilterOrdinalsStayStable() {
        XCTAssertEqual(FilterType.none.rawValue, 0)
        XCTAssertEqual(FilterType.leicaClassic.rawValue, 1)
        XCTAssertEqual(FilterType.warm.rawValue, 8)
        XCTAssertEqual(FilterType.allCases.count, 9)
    }

    func testNoneHasNoColorTransform() {
        XCTAssertNil(FilterType.none.colorMatrix)
    }

    func testBlackAndWhiteUsesAndroidLuminanceWeights() {
        let transform = FilterType.leicaBW.colorMatrix
        XCTAssertNotNil(transform)
        XCTAssertEqual(transform?.rows.0.x ?? 0, 0.213, accuracy: 0.0001)
        XCTAssertEqual(transform?.rows.0.y ?? 0, 0.715, accuracy: 0.0001)
        XCTAssertEqual(transform?.rows.0.z ?? 0, 0.072, accuracy: 0.0001)
    }
}
