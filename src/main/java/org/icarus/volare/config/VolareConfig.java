/*
 * This file is part of Volare, licensed under the MIT License (MIT).
 *
 * Copyright (c) Phosphor <https://github.com/Ph0sphorW>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package org.icarus.volare.config;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import lombok.Getter;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

/**
 * Volare 的配置文件，基于 {@link YamlConfigurationLoader} 从 {@code volare.yml} 加载。
 *
 * <p>由于本项目没有插件生命周期，配置在 {@code CraftServer} 构造时通过
 * {@link #load(Path)} 加载一次，后续直接读取静态字段。</p>
 */
@Getter
public final class VolareConfig {
  private static final String FILE_NAME = "volare.yml";

  private final boolean enableNoChunkLoad;
  private final double noChunkHeight;
  private final double noChunkSpeed;
  private final int maxBoostSeconds;
  private final double boostTargetSpeed;
  private final double boostPower;
  private final double maxBoostSpeed;
  private final double exitCruiseSpeed;
  private final boolean doSendMessages;
  private final String startMessage;
  private final String endMessage;

  private VolareConfig(final boolean enableNoChunkLoad,
                       final double noChunkHeight,
                       final double noChunkSpeed,
                       final int maxBoostSeconds,
                       final double boostTargetSpeed,
                       final double boostPower,
                       final double maxBoostSpeed,
                       final double exitCruiseSpeed,
                       final boolean doSendMessages,
                       final String startMessage,
                       final String endMessage) {
    this.enableNoChunkLoad = enableNoChunkLoad;
    this.noChunkHeight = noChunkHeight;
    this.noChunkSpeed = noChunkSpeed;
    this.maxBoostSeconds = maxBoostSeconds;
    this.boostTargetSpeed = boostTargetSpeed;
    this.boostPower = boostPower;
    this.maxBoostSpeed = maxBoostSpeed;
    this.exitCruiseSpeed = exitCruiseSpeed;
    this.doSendMessages = doSendMessages;
    this.startMessage = startMessage;
    this.endMessage = endMessage;
  }

  /**
   * 从指定目录加载配置；若文件不存在则写入默认值。
   *
   * @param directory 服务器根目录
   */
  public static void load(final Path directory) {
    final Path path = directory.resolve(FILE_NAME);
    final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().path(path).build();

    if (!Files.exists(path)) {
      try (final OutputStream output = Files.newOutputStream(path)) {
        output.write(DEFAULT_CONFIG.getBytes(java.nio.charset.StandardCharsets.UTF_8));
      } catch (final IOException exception) {
        throw new RuntimeException("Unable to write default config", exception);
      }
    }

    try {
      final var root = loader.load();
      INSTANCE = new VolareConfig(
        root.node("elytra-aeronautics", "no-chunk-load").getBoolean(true),
        root.node("elytra-aeronautics", "no-chunk-height").getDouble(500.0D),
        root.node("elytra-aeronautics", "no-chunk-speed").getDouble(-1.0D),
        root.node("elytra-aeronautics", "max-boost-seconds").getInt(3),
        root.node("elytra-aeronautics", "boost-target-speed").getDouble(60.0D),
        root.node("elytra-aeronautics", "boost-power").getDouble(1.5D),
        root.node("elytra-aeronautics", "max-boost-speed").getDouble(1000.0D),
        root.node("elytra-aeronautics", "exit-cruise-speed").getDouble(60.0D),
        root.node("elytra-aeronautics", "message").getBoolean(true),
        root.node("elytra-aeronautics", "message-start").getString("Flight enter cruise mode"),
        root.node("elytra-aeronautics", "message-end").getString("Flight exit cruise mode")
      );
    } catch (final IOException exception) {
      throw new RuntimeException("Unable to load config", exception);
    }
  }

  /**
   * 返回当前生效的配置。
   *
   * @return 配置
   */
  public static VolareConfig get() {
    return INSTANCE;
  }

  private static final String DEFAULT_CONFIG = """
    # 鞘翅航天巡航模式配置
    elytra-aeronautics:
      # 是否启用高速滑翔时不加载区块
      no-chunk-load: true
      # 触发巡航的最低高度（Y 坐标），<= 0 表示不限制
      no-chunk-height: 500.0
      # 触发巡航的最低水平速度（方块/秒），<= 0 表示不限制
      no-chunk-speed: -1.0
      # 烟花火箭加速的最大持续时间（秒），防止无限加速
      max-boost-seconds: 3
      # 低速时快速拉向的目标速度（方块/秒）；仅低于该速度时生效
      boost-target-speed: 60.0
      # 每 tick 沿视线方向叠加的恒定推力（方块/秒）；任意速度下均生效
      boost-power: 1.5
      # 加速后允许的最大速度（方块/秒），防止无上限累积到异常速度
      max-boost-speed: 1000.0
      # 退出巡航时强制修正到的最大速度（方块/秒），防止高速冲入未加载区块导致卡顿；<=0 不限制
      exit-cruise-speed: 60.0
      # 是否发送进入/退出巡航的提示消息
      message: true
      # 进入巡航时的提示
      message-start: "Flight enter cruise mode"
      # 退出巡航时的提示
      message-end: "Flight exit cruise mode"
    """;

  private static volatile VolareConfig INSTANCE = new VolareConfig(true, 500.0D, -1.0D, 3, 60.0D, 1.5D, 1000.0D, 60.0D, true, "Flight enter cruise mode", "Flight exit cruise mode");
}
