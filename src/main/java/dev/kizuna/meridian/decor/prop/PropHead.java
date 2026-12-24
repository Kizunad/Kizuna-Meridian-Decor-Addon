package dev.kizuna.meridian.decor.prop;

import net.minecraft.util.StringRepresentable;

/** 陶俑的头：左髻、右髻、戴冠、缺头。 */
public enum PropHead implements StringRepresentable {
    LEFT("left"), RIGHT("right"), CROWN("crown"), NONE("none");

    private final String id;

    PropHead(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
