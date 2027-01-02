// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Khemraj Bhattarai
import Foundation

public enum TransliterationMode { case strict, lenient }

private struct MappingFile: Decodable {
    let vowels: [String: String]
    let consonants: [String: String]
    let matras: [String: String]
    let special: [String: String]
}

public enum TransliteratorError: Error { case missingResource(String), invalidResource(String) }

public final class NepaliTransliterator {
    private let vowels: [String: String]
    private let consonants: [String: String]
    private let matras: [String: String]
    private let special: [String: String]
    private let dictionary: [String: String]
    private let corrections: [String: String]
    private let wordPattern = try! NSRegularExpression(pattern: "(\\{[^}]*\\}|https?://\\S+|www\\.\\S+|[A-Za-z~]+(?:'[A-Za-z]+)?|\\d+(?:[.,:/-]\\d+)*|\\s+|[^A-Za-z]+)")
    private let locativePattern = try! NSRegularExpression(pattern: "(?i)\\b([a-z]+)(\\s+)ma\\b")

    public init(bundle: Bundle = .main) throws {
        func data(_ name: String) throws -> Data {
            guard let url = bundle.url(forResource: name, withExtension: "json") else { throw TransliteratorError.missingResource(name) }
            return try Data(contentsOf: url)
        }
        do {
            let mapping = try JSONDecoder().decode(MappingFile.self, from: data("mapping"))
            vowels = mapping.vowels; consonants = mapping.consonants; matras = mapping.matras; special = mapping.special
            dictionary = try JSONDecoder().decode([String: String].self, from: data("dictionary"))
            corrections = try JSONDecoder().decode([String: String].self, from: data("orthography_corrections"))
        } catch { throw TransliteratorError.invalidResource(String(describing: error)) }
    }

    private func tokenize(_ input: String, table: [String: String]) -> [String] {
        let keys = table.keys.sorted { $0.count > $1.count }
        var result: [String] = []; var rest = input[...]
        while !rest.isEmpty {
            if let key = keys.first(where: { rest.hasPrefix($0) }) {
                result.append(key); rest = rest.dropFirst(key.count)
            } else {
                result.append(String(rest.first!)); rest = rest.dropFirst()
            }
        }
        return result
    }

    private func transliterateWord(_ source: String, mode: TransliterationMode) -> String {
        var value = source.replacingOccurrences(of: "M", with: "ṃ").replacingOccurrences(of: "H", with: "ḥ").lowercased()
        if let found = dictionary[value] { return found }
        if mode == .lenient {
            if value.hasSuffix("chu"), value.count > 3 { value = String(value.dropLast(3)) + "chhu" }
            else if value.hasSuffix("chan"), value.count > 4 { value = String(value.dropLast(4)) + "chhan" }
            else if value.hasSuffix("cha"), value.count > 3 { value = String(value.dropLast(3)) + "chha" }
        }
        let tokens = tokenize(value, table: vowels.merging(consonants) { _, new in new }.merging(special) { _, new in new })
        var output = ""; var i = 0
        while i < tokens.count {
            let token = tokens[i]
            let next = i + 1 < tokens.count ? tokens[i + 1] : nil
            if let consonant = consonants[token] {
                output += consonant
                if let next, let vowel = vowels[next] {
                    if next != "a" { output += matras[next] ?? "" }
                    _ = vowel
                    i += 2
                } else {
                    if let next, consonants[next] != nil { output += "्" }
                    i += 1
                }
            } else if let vowel = vowels[token] { output += vowel; i += 1 }
            else if let mark = special[token] { output += mark; i += 1 }
            else { output += token; i += 1 }
        }
        if output.hasSuffix("अ") { output.removeLast() }
        return output
    }

    private func replacingMatches(in input: String, regex: NSRegularExpression, transform: ([String]) -> String) -> String {
        let ns = input as NSString
        let matches = regex.matches(in: input, range: NSRange(location: 0, length: ns.length))
        var output = ""; var cursor = 0
        for match in matches {
            if match.range.location < cursor { continue }
            output += ns.substring(with: NSRange(location: cursor, length: match.range.location - cursor))
            var groups: [String] = []
            for index in 0..<match.numberOfRanges {
                let range = match.range(at: index)
                groups.append(range.location == NSNotFound ? "" : ns.substring(with: range))
            }
            output += transform(groups)
            cursor = NSMaxRange(match.range)
        }
        output += ns.substring(from: cursor)
        return output
    }

    public func transliterate(_ text: String, mode: TransliterationMode = .lenient, userDictionary: [String: String] = [:]) -> String {
        let custom = Dictionary(userDictionary.map { ($0.key.lowercased(), $0.value) }, uniquingKeysWith: { first, _ in first })
        let prepared = replacingMatches(in: text, regex: locativePattern) { groups in
            guard groups.count > 1 else { return groups[0] }
            let key = (groups[1] + "ma").lowercased()
            return custom[key] ?? dictionary[key].map { corrections[$0] ?? $0 } ?? groups[0]
        }
        return replacingMatches(in: prepared, regex: wordPattern) { groups in
            let token = groups[0]
            if let mapped = special[token] { return mapped }
            if token.hasPrefix("{") || token.hasPrefix("http://") || token.hasPrefix("https://") || token.hasPrefix("www.") { return token }
            if token.first?.isNumber == true { return token }
            guard let first = token.unicodeScalars.first, first.value < 128, CharacterSet.letters.contains(first) else {
                return token.map { special[String($0)] ?? String($0) }.joined()
            }
            let key = token.lowercased()
            return custom[key] ?? corrections[dictionary[key] ?? transliterateWord(token, mode: mode)] ?? dictionary[key] ?? transliterateWord(token, mode: mode)
        }
    }
}
