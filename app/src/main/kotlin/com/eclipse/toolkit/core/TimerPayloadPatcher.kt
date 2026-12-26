package com.eclipse.toolkit.core

import android.os.Build
import java.io.ByteArrayInputStream
import java.io.InputStream

internal object TimerPayloadPatcher {
    fun prepare(input: InputStream): InputStream {
        val payload = input.use { it.readBytes() }
        val identifiers = listOfNotNull(Build.MODEL, Build.DEVICE, Build.PRODUCT, Build.BOARD)
        val isFindX9sPro = identifiers.any {
            it.contains("PME110", ignoreCase = true) ||
                it.contains("Find X9s Pro", ignoreCase = true)
        }
        if (!isFindX9sPro) return ByteArrayInputStream(payload)

        val copyProcessSiteOffset = 0x63A8
        val taskAllocSizeOffset = 0x63B0
        check(readLittleEndianLong(payload, copyProcessSiteOffset) == 0xF5DF4L) {
            "timer13 PME110 profile layout changed; refusing to deploy patched payload"
        }
        val currentSize = readLittleEndianLong(payload, taskAllocSizeOffset)
        check(currentSize == 0x1440L || currentSize == 0x1640L) {
            "unexpected PME110 task cache size 0x${currentSize.toString(16)}"
        }
        writeLittleEndianLong(payload, taskAllocSizeOffset, 0x1640L)
        replaceUniqueAscii(
            payload,
            "OnePlus 15T / Ace 6T / Ace 6 Ultra / Ace 7 / Ace 7 Pro / OPPO Find N6 (gb1d12d482d76)",
            "OPPO Find X9s Pro PME110 (gb1d12d482d76)",
        )
        return ByteArrayInputStream(payload)
    }

    private fun readLittleEndianLong(bytes: ByteArray, offset: Int): Long {
        require(offset >= 0 && offset + Long.SIZE_BYTES <= bytes.size)
        var value = 0L
        repeat(Long.SIZE_BYTES) { index ->
            value = value or ((bytes[offset + index].toLong() and 0xFFL) shl (index * 8))
        }
        return value
    }

    private fun writeLittleEndianLong(bytes: ByteArray, offset: Int, value: Long) {
        require(offset >= 0 && offset + Long.SIZE_BYTES <= bytes.size)
        repeat(Long.SIZE_BYTES) { index ->
            bytes[offset + index] = (value ushr (index * 8)).toByte()
        }
    }

    private fun replaceUniqueAscii(bytes: ByteArray, old: String, replacement: String) {
        val oldBytes = old.toByteArray(Charsets.US_ASCII)
        val replacementBytes = replacement.toByteArray(Charsets.US_ASCII)
        require(replacementBytes.size <= oldBytes.size)
        var found = -1
        for (offset in 0..bytes.size - oldBytes.size) {
            var matches = true
            for (index in oldBytes.indices) {
                if (bytes[offset + index] != oldBytes[index]) {
                    matches = false
                    break
                }
            }
            if (matches) {
                check(found == -1) { "profile label is not unique" }
                found = offset
            }
        }
        check(found >= 0) { "expected timer13 profile label was not found" }
        bytes.fill(0.toByte(), found, found + oldBytes.size)
        replacementBytes.copyInto(bytes, found)
    }
}
