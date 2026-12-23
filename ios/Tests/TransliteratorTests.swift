// SPDX-License-Identifier: MIT
import XCTest
@testable import NepaliTranslit

final class TransliteratorTests: XCTestCase {
    private struct Vector: Decodable { let input: String; let expected: String }

    func testSharedConformanceVectors() throws {
        let bundle = Bundle(for: NepaliTranslitApp.self)
        let engine = try NepaliTransliterator(bundle: bundle)
        let url = try XCTUnwrap(bundle.url(forResource: "test-vectors", withExtension: "json"))
        let vectors = try JSONDecoder().decode([Vector].self, from: Data(contentsOf: url))
        for vector in vectors {
            XCTAssertEqual(engine.transliterate(vector.input), vector.expected, "Input: \(vector.input)")
        }
    }
}
