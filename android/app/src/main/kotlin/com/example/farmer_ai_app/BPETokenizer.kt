package com.example.farmer_ai_app

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.BufferedReader
import java.io.InputStreamReader

class BPETokenizer(context: Context) {
    private val vocab: Map<String, Int>
    private val reverseVocab: Map<Int, String>
    private val bpeMerges: List<Pair<String, String>>

    init {
        // Load vocab.json
        val vocabJson = context.assets.open("flutter_assets/assets/vocab.json").bufferedReader().use { it.readText() }
        vocab = Gson().fromJson(vocabJson, object : TypeToken<Map<String, Int>>() {}.type)
        reverseVocab = vocab.entries.associate { it.value to it.key }

        // Load merges.txt
        val mergesText = context.assets.open("flutter_assets/assets/merges.txt").bufferedReader().readLines()
        bpeMerges = mergesText.drop(1).map { line ->
            val parts = line.split(" ")
            Pair(parts[0], parts[1])
        }
    }

    private val byteEncoder: Map<Int, Char> by lazy {
        val bs = mutableListOf<Int>()
        bs.addAll('!'.code..'~'.code)
        bs.addAll('¡'.code..'¬'.code)
        bs.addAll('®'.code..'ÿ'.code)

        val cs = bs.toMutableList()
        var n = 0
        for (b in 0..255) {
            if (b !in bs) {
                bs.add(b)
                cs.add(256 + n)
                n++
            }
        }

        bs.zip(cs.map { it.toChar() }).toMap()
    }

    private val byteDecoder: Map<Char, Int> by lazy {
        byteEncoder.entries.associate { it.value to it.key }
    }

    private val pattern = Regex(
        """'s|'t|'re|'ve|'m|'ll|'d| ?\p{L}+| ?\p{N}+| ?[^\s\p{L}\p{N}]+|\s+(?!\S)|\s+"""
    )

    private fun getPairs(word: List<String>): Set<Pair<String, String>> {
        val pairs = mutableSetOf<Pair<String, String>>()
        var prevChar = word[0]
        for (i in 1 until word.size) {
            pairs.add(Pair(prevChar, word[i]))
            prevChar = word[i]
        }
        return pairs
    }

    private fun bpe(token: String): String {
        if (token.length <= 1) return token

        var word = token.map { it.toString() }.toMutableList()
        var pairs = getPairs(word)

        while (true) {
            val bigram = pairs.minByOrNull { pair ->
                bpeMerges.indexOfFirst { it == pair }.let { if (it == -1) Int.MAX_VALUE else it }
            } ?: break

            val bigramIndex = bpeMerges.indexOfFirst { it == bigram }
            if (bigramIndex == -1) break

            val (first, second) = bigram
            val newWord = mutableListOf<String>()
            var i = 0

            while (i < word.size) {
                val j = word.subList(i, word.size).indexOf(first)
                if (j == -1) {
                    newWord.addAll(word.subList(i, word.size))
                    break
                }

                newWord.addAll(word.subList(i, i + j))
                i += j

                if (i < word.size - 1 && word[i] == first && word[i + 1] == second) {
                    newWord.add(first + second)
                    i += 2
                } else {
                    newWord.add(word[i])
                    i += 1
                }
            }

            word = newWord
            if (word.size == 1) break
            pairs = getPairs(word)
        }

        return word.joinToString(" ")
    }

    fun encode(text: String): LongArray {
        val tokens = mutableListOf<Int>()

        pattern.findAll(text).forEach { match ->
            val token = match.value.toByteArray(Charsets.UTF_8)
                .map { byteEncoder[it.toInt() and 0xFF] }
                .joinToString("")

            bpe(token).split(" ").forEach { bpeToken ->
                vocab[bpeToken]?.let { tokens.add(it) }
            }
        }

        return tokens.map { it.toLong() }.toLongArray()
    }

    fun decode(tokens: LongArray): String {
        val text = tokens.toList().mapNotNull { reverseVocab[it.toInt()] }.joinToString("")
        return text.map { byteDecoder[it]?.toByte() ?: it.code.toByte() }
            .toByteArray()
            .toString(Charsets.UTF_8)
    }
}
