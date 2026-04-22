package com.lokworld.channel.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

/**
 * 宠物实体 - 对齐后端 PetResponse Schema
 */
@Entity(tableName = "pets")
data class Pet(
    @PrimaryKey
    @SerializedName("id")
    val id: Long,

    @SerializedName("pet_no")
    val petNo: String, // 宠物编号

    @SerializedName("name")
    val name: String, // 宠物名称

    @SerializedName("element_type")
    val elementType: String, // 主属性

    @SerializedName("second_element")
    val secondElement: String?, // 副属性

    @SerializedName("category")
    val category: String, // 属性类别

    @SerializedName("evolution_stage")
    val evolutionStage: Int = 1, // 进化阶段

    @SerializedName("blood_line")
    val bloodLine: String?, // 血脉/系别

    @SerializedName("rarity")
    val rarity: String = "common",

    @SerializedName("hp")
    val hp: Int = 0, // HP种族值

    @SerializedName("attack")
    val attack: Int = 0, // 攻击种族值

    @SerializedName("defense")
    val defense: Int = 0, // 防御种族值

    @SerializedName("sp_attack")
    val spAttack: Int = 0, // 特攻种族值

    @SerializedName("sp_defense")
    val spDefense: Int = 0, // 特防种族值

    @SerializedName("speed")
    val speed: Int = 0, // 速度种族值

    @SerializedName("description")
    val description: String?, // 描述

    @SerializedName("image_url")
    val imageUrl: String?, // 图片URL

    @SerializedName("obtain_method")
    val obtainMethod: String?, // 获取方式

    // JSON字符串存储复杂数据
    val skillsJson: String? = null,
    val evolutionInfoJson: String? = null,
    val captureInfoJson: String? = null,
    val variantInfoJson: String? = null,
    val recommendedStatsJson: String? = null
) {
    /**
     * 获取稀有度颜色
     */
    fun getRarityColor(): Int {
        return when (rarity.lowercase()) {
            "legend", "legendary" -> 0xFFFFD700.toInt()
            "epic" -> 0xFF9C27B0.toInt()
            "rare" -> 0xFF2196F3.toInt()
            "uncommon" -> 0xFF4CAF50.toInt()
            else -> 0xFF9E9E9E.toInt()
        }
    }

    /**
     * 获取稀有度名称
     */
    fun getRarityName(): String {
        return when (rarity.lowercase()) {
            "legend", "legendary" -> "传说"
            "epic" -> "史诗"
            "rare" -> "稀有"
            "uncommon" -> "优秀"
            else -> "普通"
        }
    }
}

/**
 * 宠物对比结果
 */
data class PetCompareResult(
    val attribute: String,
    val pet1Value: Int,
    val pet2Value: Int,
    val difference: Int,
    val winner: Int // 0: 平局, 1: pet1胜, 2: pet2胜
)

/**
 * 宠物对比响应
 */
data class PetCompareResponse(
    val pets: List<Pet>
)

/**
 * 宠物列表响应
 */
data class PetListResponse(
    @SerializedName("total")
    val total: Int,

    @SerializedName("page")
    val page: Int,

    @SerializedName("page_size")
    val pageSize: Int,

    @SerializedName("items")
    val items: List<Pet>
)
