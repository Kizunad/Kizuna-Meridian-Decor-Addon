package dev.kizuna.meridian.decor.prop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

/**
 * 建筑模板里要摆的一件。
 *
 * @param pos    头格的模板坐标，就是玩家手放时点中的那一格
 * @param facing 模板坐标系里正面朝哪边，跟着建筑一起转
 * @param chance 放出来的机会，不写必放
 * @param group  同组的一起抽，抽中 pick 件；抽中的仍要过自己的 chance
 * @param pick   以组里排在最前的那件写的为准
 * @param state  要改的方块属性，比如灯先灭着
 */
public record PropPlacement(Identifier id, BlockPos pos, Direction facing, float chance, Optional<String> group,
        int pick, Map<String, String> state) {
    private static final Codec<Direction> HORIZONTAL = Direction.CODEC.validate(side -> side.getAxis().isHorizontal()
            ? DataResult.success(side) : DataResult.error(() -> "摆件只能朝四方，不能朝 " + side));
    public static final Codec<PropPlacement> CODEC = RecordCodecBuilder.create(fields -> fields.group(
            Identifier.CODEC.fieldOf("id").forGetter(PropPlacement::id),
            BlockPos.CODEC.fieldOf("pos").forGetter(PropPlacement::pos),
            HORIZONTAL.fieldOf("facing").forGetter(PropPlacement::facing),
            Codec.floatRange(0, 1).optionalFieldOf("chance", 1F).forGetter(PropPlacement::chance),
            Codec.STRING.optionalFieldOf("group").forGetter(PropPlacement::group),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("pick", 1).forGetter(PropPlacement::pick),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("state", Map.of())
                    .forGetter(PropPlacement::state)
    ).apply(fields, PropPlacement::new));
}
