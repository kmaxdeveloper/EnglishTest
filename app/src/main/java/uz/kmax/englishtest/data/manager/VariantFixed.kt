package uz.kmax.englishtest.data.manager

import kotlin.random.Random

object VariantFixed {
    fun fixTestVariant(testCount: Int, lastVariant: Int): Int {
        if (testCount == 1) {
            return 1
        } else {
            var randomTest: Int = Random.nextInt(1, testCount)
            return if (lastVariant == randomTest) {
                if (randomTest == testCount){
                    randomTest-1
                }else{
                    randomTest+1
                }
            } else {
                randomTest
            }
        }
    }

    fun random(testCount: Int): Int {
        val random = Random.nextInt(0, testCount)
        if (random == 0) {
            return 1
        } else if (random == testCount + 1) {
            return random - 1
        }
        return random
    }
}