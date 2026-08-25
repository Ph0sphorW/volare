/*
 * This file is part of Volare, licensed under the GNU GPL-3.0.
 * Copyright (c) Phosphor <https://github.com/Ph0sphorW>
 */
package org.icarus.volare.config;

import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import de.exlll.configlib.YamlConfigurations;
import lombok.Getter;

import java.nio.file.Path;

@Getter
@Configuration
public final class VolareConfig {

  @Comment("是否启用高速滑翔时不加载区块")
  public boolean enableNoChunkLoad = true;

  @Comment("触发巡航的最低高度（Y 坐标），<= 0 表示不限制")
  public double noChunkHeight = 500.0D;

  @Comment("触发巡航的最低水平速度（方块/秒），<= 0 表示不限制")
  public double noChunkSpeed = -1.0D;

  @Comment("烟花火箭加速的最大持续时间（秒），防止无限加速")
  public int maxBoostSeconds = 3;

  @Comment("低速时快速拉向的目标速度（方块/秒）；仅低于该速度时生效")
  public double boostTargetSpeed = 60.0D;

  @Comment("每 tick 沿视线方向叠加的恒定推力（方块/秒）；任意速度下均生效")
  public double boostPower = 1.5D;

  @Comment("加速后允许的最大速度（方块/秒）")
  public double maxBoostSpeed = 1000.0D;

  @Comment("退出巡航时强制修正到的最大速度（方块/秒）；<=0 不限制")
  public double exitCruiseSpeed = 60.0D;

  @Comment("是否发送进入/退出巡航的提示消息")
  public boolean doSendMessages = true;

  @Comment("进入巡航时的提示")
  public String startMessage = "Flight enter cruise mode";

  @Comment("退出巡航时的提示")
  public String endMessage = "Flight exit cruise mode";

  public static void load(final Path directory) {
    final Path path = directory.resolve("volare.yml");
    INSTANCE = YamlConfigurations.update(
      path,
      VolareConfig.class,
      builder -> builder.header("Volare configuration")
    );
  }

  public static VolareConfig get() {
    return INSTANCE;
  }

  private static volatile VolareConfig INSTANCE = new VolareConfig();
}
