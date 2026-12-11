package io.github.armikas.mrlt;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

public record HTXConfiguration(
        List<String> channelLabels,
        int quickAccessChannel
) {
    public static final int CHANNEL_COUNT = 15;
    public static final int DEFAULT_QUICK_ACCESS_CHANNEL = 15;
    public static final int MAX_LABEL_LENGTH = 24;

    private static final Codec<List<String>> CHANNEL_LABELS_CODEC =
            Codec.STRING.listOf().comapFlatMap(
                    labels -> {
                        if (labels.size()!= CHANNEL_COUNT) {
                            return DataResult.error(
                                    () -> "HTX configuration must contain exactly "
                                            + CHANNEL_COUNT
                                            + " channel labels"
                            );
                        }

                        return DataResult.success(List.copyOf(labels));
                    },
                    List::copyOf
            );

    public static final Codec<HTXConfiguration> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(
                    CHANNEL_LABELS_CODEC
                            .fieldOf("channel_labels")
                            .forGetter(HTXConfiguration::channelLabels),
                    Codec.intRange(1, CHANNEL_COUNT)
                            .fieldOf("quick_access_channel")
                            .forGetter(HTXConfiguration::quickAccessChannel)
            ).apply(instance, HTXConfiguration::new));

    public HTXConfiguration {
        channelLabels = List.copyOf(channelLabels);

        if (channelLabels.size()!= CHANNEL_COUNT) {
            throw new IllegalArgumentException(
                    "HTX configuration must contain exactly "
                            + CHANNEL_COUNT
                            + " channel labels"
            );
        }

        if (quickAccessChannel < 1
                || quickAccessChannel > CHANNEL_COUNT) {
            throw new IllegalArgumentException(
                    "Quick Access channel must be between 1 and "
                            + CHANNEL_COUNT
            );
        }
    }

    public static HTXConfiguration createDefault() {
        List<String> labels = IntStream
                .rangeClosed(1, CHANNEL_COUNT)
                .mapToObj(channel -> "Channel " + channel)
                .toList();

        return new HTXConfiguration(
                labels,
                DEFAULT_QUICK_ACCESS_CHANNEL
        );
    }

    public String channelLabel(int channel) {
        validateChannel(channel);
        return channelLabels.get(channel - 1);
    }

    public HTXConfiguration withChannelLabel(
            int channel,
            String label
    ) {
        validateChannel(channel);
        Objects.requireNonNull(label, "label");

        List<String> updatedLabels =
                new ArrayList<>(channelLabels);

        updatedLabels.set(channel - 1, label);

        return new HTXConfiguration(
                updatedLabels,
                quickAccessChannel
        );
    }

    public HTXConfiguration withQuickAccessChannel(int channel) {
        validateChannel(channel);

        return new HTXConfiguration(
                channelLabels,
                channel
        );
    }

    private static void validateChannel(int channel) {
        if (channel < 1 || channel > CHANNEL_COUNT) {
            throw new IllegalArgumentException(
                    "Channel must be between 1 and "
                            + CHANNEL_COUNT
            );
        }
    }
}