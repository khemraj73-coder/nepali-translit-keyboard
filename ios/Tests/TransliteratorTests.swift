// SPDX-License-Identifier: MIT
import XCTest
@testable import NepaliTranslit

private final class TestBundleToken {}\n\nfinal class TransliteratorTests: XCTestCase {
    private struct Vector: Decodable { let input: String; let expected: String }

    func testSharedConformanceVectors() throws {
        let bundle = Bundle(for: TestBundleToken.self)
        let engine = try NepaliTransliterator(bundle: bundle)
        let url = try XCTUnwrap(bundle.url(forResource: "test-vectors", withExtension: "json"))
        let vectors = try JSONDecoder().decode([Vector].self, from: Data(contentsOf: url))
        for vector in vectors {
            XCTAssertEqual(engine.transliterate(vector.input), vector.expected, "Input: \(vector.input)")
        }
    }
}
