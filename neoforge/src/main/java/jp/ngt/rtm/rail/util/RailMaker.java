package jp.ngt.rtm.rail.util;

import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** マーカーから線形を作る */
public final class RailMaker {
    public final int fixRTMRailMapVersion;
    private final List<RailPosition> rpList;

    @Deprecated
    public RailMaker(Level world, List<RailPosition> par2) {
        this(world, par2, 0);
    }

    public RailMaker(Level world, List<RailPosition> par2, int fixRTMRailMapVersion) {
        this.rpList = par2;
        this.fixRTMRailMapVersion = fixRTMRailMapVersion;
    }

    @Deprecated
    public RailMaker(Level world, RailPosition[] par2) {
        this(world, par2, 0);
    }

    public RailMaker(Level world, RailPosition[] par2, int fixRTMRailMapVersion) {
        this(world, new ArrayList<>(Arrays.asList(par2)), fixRTMRailMapVersion);
    }

    /** スクリプト用 */
    public RailMaker(Object world, Object positions, int fixRTMRailMapVersion) {
        List<RailPosition> list = new ArrayList<>();
        collectRailPositions(positions, list, 0);
        if (list.isEmpty()) {
            // 1 つも無ければ失敗する
            jp.ngt.ngtlib.io.NGTLog.debug("[RailMaker] レール位置が 1 つも取れなかった: %s",
                positions == null ? "null" : positions.getClass().getName());
        }
        this.rpList = list;
        this.fixRTMRailMapVersion = fixRTMRailMapVersion;
    }

    /** JS の配列も受ける */
    private static void collectRailPositions(Object src, List<RailPosition> out, int depth) {
        if (src == null || depth > 4) {
            return;
        }
        if (src instanceof RailPosition rp) {
            out.add(rp);
        } else if (src instanceof RailPosition[] arr) {
            out.addAll(Arrays.asList(arr));
        } else if (src instanceof Object[] arr) {
            for (Object o : arr) {
                collectRailPositions(o, out, depth + 1);
            }
        } else if (src instanceof Iterable<?> it) {
            for (Object o : it) {
                collectRailPositions(o, out, depth + 1);
            }
        } else if (src instanceof java.util.Map<?, ?> m) {
            // JS の配列
            for (Object o : m.values()) {
                collectRailPositions(o, out, depth + 1);
            }
        }
    }

    @Deprecated
    public RailMaker(List<RailPosition> positions) {
        this(null, new ArrayList<>(positions), 0);
    }

    @Deprecated
    public RailMaker(RailPosition[] positions) {
        this(null, positions, 0);
    }

    private SwitchType getSwitchType() {
        if (this.rpList.size() == 3) {
            int i0 = this.rpList.stream().mapToInt(rp -> (rp.switchType == 1) ? 1 : 0).sum();

            if (i0 == 1) {
                return new SwitchType.SwitchBasic(fixRTMRailMapVersion);
            }
        } else if (this.rpList.size() == 4) {
            int i0 = this.rpList.stream().mapToInt(rp -> (rp.switchType == 1) ? 1 : 0).sum();

            if (i0 == 2) {
                if (fixRTMRailMapVersion >= 1) {
                    return new SwitchTypeSingleCrossFixRTMV1(fixRTMRailMapVersion);
                } else {
                    return new SwitchType.SwitchSingleCross(fixRTMRailMapVersion);
                }
            } else if (i0 == 4) {
                for (int i = 0; i < this.rpList.size(); ++i) {
                    for (int j = i + 1; j < this.rpList.size(); ++j) // 全部の組
                    {
                        if (this.rpList.get(i).direction == this.rpList.get(j).direction) {
                            return new SwitchType.SwitchScissorsCross(fixRTMRailMapVersion);
                        }
                    }
                }
                return new SwitchType.SwitchDiamondCross(fixRTMRailMapVersion);
            }
        }

        return null;
    }

    public SwitchType getSwitch() {
        // 失敗の理由をログに残す
        try {
            SwitchType type = this.getSwitchType();
            if (type == null) {
                jp.ngt.ngtlib.io.NGTLog.debug(
                    "[RailMaker] getSwitch: 分岐種別が決まらない (rp=%d, switchType=1 の数=%d)",
                    this.rpList.size(),
                    this.rpList.stream().mapToInt(rp -> (rp.switchType == 1) ? 1 : 0).sum());
                return null;
            }
            List<RailPosition> switchList = new ArrayList<>(); // 分岐あり
            List<RailPosition> normalList = new ArrayList<>(); // 分岐なし
            this.rpList.forEach(rp -> (rp.switchType == 1 ? switchList : normalList).add(rp));

            if (type.init(switchList, normalList)) {
                return type;
            }
            // 失敗した向きの組
            StringBuilder dirs = new StringBuilder();
            this.rpList.forEach(rp -> dirs.append(String.format("(%d,%d,%d dir=%d sw=%d) ",
                    rp.blockX, rp.blockY, rp.blockZ, rp.direction, rp.switchType)));
            jp.ngt.ngtlib.io.NGTLog.debug("[RailMaker] getSwitch: 頂点 %s", dirs.toString().trim());
            jp.ngt.ngtlib.io.NGTLog.debug(
                "[RailMaker] getSwitch: %s.init が false (分岐あり=%d 分岐なし=%d)",
                type.getClass().getSimpleName(), switchList.size(), normalList.size());
            return null;
        } catch (Throwable t) {
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.error(
                "[RTMU] 分岐生成で例外 (SRB3 はこれを握りつぶすためログに出なかった)。rp={}",
                this.rpList.size(), t);
            throw t;
        }
    }
}
