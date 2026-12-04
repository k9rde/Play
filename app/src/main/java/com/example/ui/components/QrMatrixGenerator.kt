package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Pure Kotlin QR Code matrix generator (Byte mode, Error Correction L, Versions 1..4)
 * supporting scannable invite links up to 78 UTF-8 bytes without external dependencies.
 */
object QrMatrixGenerator {

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11d
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun rsRemainder(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val res = IntArray(data.size + ecCount)
        data.copyInto(res)
        for (i in data.indices) {
            val factor = res[i]
            if (factor != 0) {
                for (j in gen.indices) {
                    res[i + j] = res[i + j] xor gfMul(gen[j], factor)
                }
            }
        }
        return res.copyOfRange(data.size, res.size)
    }

    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewords: Int,
        val alignmentPos: IntArray,
    )

    // EC Level L specifications for Versions 1..4 (all single block)
    private val specs = listOf(
        VersionSpec(1, 21, 19, 7, intArrayOf()),
        VersionSpec(2, 25, 34, 10, intArrayOf(6, 18)),
        VersionSpec(3, 29, 55, 15, intArrayOf(6, 22)),
        VersionSpec(4, 33, 80, 20, intArrayOf(6, 26)),
    )

    fun encode(text: String): Array<BooleanArray> {
        val bytes = text.toByteArray(Charsets.UTF_8)
        val spec = specs.firstOrNull { bytes.size + 2 <= it.dataCodewords } ?: specs.last()
        val usableBytes = bytes.copyOf(minOf(bytes.size, spec.dataCodewords - 2))

        val bits = ArrayList<Int>(spec.dataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value ushr i) and 1)
            }
        }

        // Byte mode indicator 0100 + 8-bit length
        appendBits(0b0100, 4)
        appendBits(usableBytes.size, 8)
        usableBytes.forEach { appendBits(it.toInt() and 0xFF, 8) }

        val maxBits = spec.dataCodewords * 8
        val termBits = minOf(4, maxBits - bits.size)
        repeat(termBits) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        val dataCodewords = IntArray(spec.dataCodewords)
        var byteIdx = 0
        var i = 0
        while (i < bits.size && byteIdx < dataCodewords.size) {
            var b = 0
            for (k in 0 until 8) {
                b = (b shl 1) or bits[i + k]
            }
            dataCodewords[byteIdx++] = b
            i += 8
        }
        val padBytes = intArrayOf(0xEC, 0x11)
        var padIdx = 0
        while (byteIdx < dataCodewords.size) {
            dataCodewords[byteIdx++] = padBytes[padIdx % 2]
            padIdx++
        }

        val ecCodewords = rsRemainder(dataCodewords, spec.ecCodewords)
        val allBytes = dataCodewords + ecCodewords

        val size = spec.size
        val matrix = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        fun setModule(r: Int, c: Int, black: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                matrix[r][c] = black
                reserved[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = top + r
                    val cc = left + c
                    if (rr !in 0 until size || cc !in 0 until size) continue
                    val black = (r in 0..6 && c in 0..6) && (
                        r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)
                        )
                    setModule(rr, cc, black)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // Timing patterns
        for (idx in 8 until size - 8) {
            val isBlack = idx % 2 == 0
            if (!reserved[6][idx]) setModule(6, idx, isBlack)
            if (!reserved[idx][6]) setModule(idx, 6, isBlack)
        }

        // Alignment patterns
        for (ar in spec.alignmentPos) {
            for (ac in spec.alignmentPos) {
                if (reserved[ar][ac]) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val black = maxOf(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
                        setModule(ar + dr, ac + dc, black)
                    }
                }
            }
        }

        // Dark module
        setModule(size - 8, 8, true)

        // Reserve format info cells
        for (k in 0..8) {
            if (k != 6) {
                reserved[8][k] = true
                reserved[k][8] = true
            }
        }
        for (k in size - 8 until size) {
            reserved[8][k] = true
            reserved[k][8] = true
        }

        // Place data bits in zig-zag order
        var bitStreamIdx = 0
        val totalBits = allBytes.size * 8
        var col = size - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col--
            var row = if (upward) size - 1 else 0
            while (row in 0 until size) {
                for (dc in 0..1) {
                    val c = col - dc
                    if (!reserved[row][c]) {
                        val bit = if (bitStreamIdx < totalBits) {
                            val b = allBytes[bitStreamIdx / 8]
                            ((b ushr (7 - (bitStreamIdx % 8))) and 1) == 1
                        } else {
                            false
                        }
                        bitStreamIdx++
                        // Mask 0: (row + col) % 2 == 0
                        matrix[row][c] = if ((row + c) % 2 == 0) !bit else bit
                    }
                }
                row += if (upward) -1 else 1
            }
            upward = !upward
            col -= 2
        }

        // Write Format Info for EC Level L (01) + Mask 0 (000) -> BCH = 0x77C4 (111011111000100)
        val formatBits = 0b111011111000100
        for (k in 0 until 15) {
            val bit = ((formatBits ushr (14 - k)) and 1) == 1
            if (k < 6) setModule(8, k, bit)
            else if (k < 8) setModule(8, k + 1, bit)
            else setModule(8, size - 15 + k, bit)

            if (k < 8) setModule(size - 1 - k, 8, bit)
            else if (k == 8) setModule(7, 8, bit)
            else setModule(14 - k, 8, bit)
        }

        return matrix
    }
}

@Composable
fun QrCodeBox(
    content: String,
    modifier: Modifier = Modifier,
) {
    val matrix = remember(content) { QrMatrixGenerator.encode(content) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .padding(14.dp),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val n = matrix.size
            val cellSize = size.minDimension / n.toFloat()
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = Color(0xFF0A1428),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize + 0.5f, cellSize + 0.5f),
                        )
                    }
                }
            }
        }
    }
}
