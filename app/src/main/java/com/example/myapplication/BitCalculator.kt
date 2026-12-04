package com.example.myapplication

object BitCalculator {
    fun getBit(value: Int, position: Int): Int {
        return (value shr position) and 1
    }

    fun toggleBit(value: Int, position: Int): Int {
        return value xor (1 shl position)
    }

    fun setBit(value: Int, position: Int, bit: Int): Int {
        return if (bit == 1) {
            value or (1 shl position)
        } else {
            value and (1 shl position).inv()
        }
    }

    fun reset(): Int = 0

    fun random(): Int = (Math.random() * Int.MAX_VALUE).toInt()

    fun not(value: Int): Int = value.inv()

    fun shiftLeft(value: Int, positions: Int): Int = value shl positions
    fun shiftRight(value: Int, positions: Int): Int = value shr positions
    fun shiftRightUnsigned(value: Int, positions: Int): Int = value ushr positions

    fun and(a: Int, b: Int): Int = a and b
    fun or(a: Int, b: Int): Int = a or b
    fun xor(a: Int, b: Int): Int = a xor b

    fun toBinaryString(value: Int): String {
        return String.format("%32s", Integer.toBinaryString(value)).replace(' ', '0')
    }

    fun toHexString(value: Int): String {
        return "0x" + String.format("%08X", value)
    }
}