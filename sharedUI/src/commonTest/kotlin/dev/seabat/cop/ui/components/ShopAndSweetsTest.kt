package dev.seabat.cop.ui.components

import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShopAndSweetsTest {
    private val tart = Sweets(id = 5, name = "タルト", shopId = 7, shopName = "店")
    private val otherTart = Sweets(id = 6, name = "タルト", shopId = 8, shopName = "別の店")

    @Test
    fun スイーツを選ぶとお店も入りお店を変えるとスイーツの選択を外す() {
        val selected = ShopAndSweets().withSweets(tart)
        assertEquals(7, selected.shopId)
        assertEquals("店", selected.shopName)
        assertNull(selected.withShopName("別の店").sweetsId)
        assertNull(selected.withShop(Shop(id = 8, name = "別の店")).sweetsId)
        assertNull(selected.withSweetsName("プリン").sweetsId)
        assertEquals(7, selected.withSweetsName("プリン").shopId)
    }

    @Test
    fun スイーツの候補を入力したお店と名前で絞る() {
        val all = listOf(tart, otherTart)
        val form = ShopAndSweets()
        assertEquals(all, form.sweetsCandidates(all))
        assertEquals(listOf(otherTart), form.withShopName("別").sweetsCandidates(all))
        assertEquals(listOf(tart), form.withShop(Shop(id = 7, name = "店")).sweetsCandidates(all))
        assertTrue(form.withSweetsName("プリン").sweetsCandidates(all).isEmpty())
        assertTrue(form.withSweets(tart).sweetsCandidates(all).isEmpty())
    }

    @Test
    fun 登録済みのお店につながらないときだけ知らせる() {
        val shops = listOf(Shop(id = 1, name = "店"))
        assertFalse(ShopAndSweets(shopName = " ").isUnregisteredShop(shops))
        assertFalse(ShopAndSweets(shopName = " 店 ").isUnregisteredShop(shops))
        assertFalse(ShopAndSweets().withShop(shops.first()).isUnregisteredShop(shops))
        assertTrue(ShopAndSweets(shopName = "別の店").isUnregisteredShop(shops))
    }

    @Test
    fun 登録済みのスイーツにつながらないときだけ知らせる() {
        val all = listOf(tart)
        val form = ShopAndSweets(sweetsName = "タルト")
        assertFalse(form.isUnregisteredSweets(all))
        assertFalse(form.withShopName(" 店 ").isUnregisteredSweets(all))
        assertTrue(form.withShopName("別の店").isUnregisteredSweets(all))
        assertTrue(form.copy(shopName = "店", sweetsName = "プリン").isUnregisteredSweets(all))
    }
}
