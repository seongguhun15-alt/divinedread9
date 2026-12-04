package com.divinedread.client.render;

import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * СГЕНЕРИРОВАНО tools/hollow_god_shape.py - не править руками.
 * Поблочная «билдерская» форма Пустого Бога: кубы каждой части модели.
 */
@OnlyIn(Dist.CLIENT)
final class HollowGodShape {
    static CubeListBuilder leftThigh() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(94, 84).addBox(-3F, 0F, -2.5F, 7F, 2F, 5F);
        b.texOffs(108, 84).addBox(-2F, 2F, -2F, 5F, 3F, 4F);
        b.texOffs(68, 65).addBox(-2.5F, 5F, -2.5F, 6F, 2F, 5F);
        b.texOffs(76, 80).addBox(-3F, 7F, -2F, 5F, 2F, 5F);
        b.texOffs(90, 17).addBox(-3F, 9F, -3F, 5F, 2F, 5F);
        b.texOffs(70, 76).addBox(-2.5F, 11F, -2.5F, 5F, 2F, 5F);
        b.texOffs(64, 38).addBox(-3F, 13F, -3F, 5F, 2F, 5F);
        b.texOffs(104, 70).addBox(-1.5F, 15F, -2F, 4F, 2F, 5F);
        b.texOffs(7, 68).addBox(-3F, 17F, -2.5F, 5F, 3F, 5F);
        b.texOffs(75, 53).addBox(-2.5F, 20F, -1.5F, 4F, 2F, 4F);
        b.texOffs(7, 76).addBox(-2.5F, 22F, -2.5F, 5F, 3F, 5F);
        b.texOffs(25, 27).addBox(0.5F, 7F, 2F, 2F, 1F, 1F);
        b.texOffs(85, 90).addBox(-3F, 3F, -2F, 1F, 3F, 3F);
        b.texOffs(87, 75).addBox(-3F, 3F, -1F, 1F, 2F, 2F);
        b.texOffs(11, 84).addBox(-1F, 17F, -3F, 3F, 2F, 1F);
        b.texOffs(76, 85).addBox(-3F, 15F, 0.5F, 1F, 2F, 1F);
        b.texOffs(79, 23).addBox(2F, 9F, -2F, 1F, 2F, 2F);
        b.texOffs(16, 77).addBox(-3F, 20F, -3.5F, 6F, 5F, 6F);
        b.texOffs(95, 73).addBox(-1F, 19F, -4.5F, 3F, 3F, 2F);
        return b;
    }

    static CubeListBuilder leftShin() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(94, 8).addBox(-2F, 1F, -2.8F, 4F, 2F, 5F);
        b.texOffs(28, 11).addBox(-2F, 3F, -3.3F, 4F, 3F, 5F);
        b.texOffs(107, 12).addBox(-2.5F, 6F, -2.3F, 4F, 2F, 4F);
        b.texOffs(27, 46).addBox(-1.5F, 8F, -2.3F, 3F, 2F, 3F);
        b.texOffs(3, 49).addBox(-2F, 10F, -2.3F, 4F, 2F, 4F);
        b.texOffs(30, 83).addBox(-2F, 12F, -1.3F, 5F, 2F, 3F);
        b.texOffs(42, 40).addBox(-3F, 14F, -1.8F, 5F, 2F, 3F);
        b.texOffs(87, 11).addBox(-2F, 16F, -2.8F, 4F, 2F, 4F);
        b.texOffs(2, 80).addBox(-2.5F, 18F, -3.3F, 5F, 3F, 5F);
        b.texOffs(78, 69).addBox(-3.5F, 4F, 0.5F, 2F, 1F, 1F);
        b.texOffs(32, 14).addBox(-0.5F, 3F, 1.5F, 1F, 3F, 2F);
        b.texOffs(79, 37).addBox(-0.5F, 7F, -3.5F, 2F, 1F, 2F);
        b.texOffs(113, 25).addBox(-3.5F, 5F, 0F, 2F, 3F, 2F);
        b.texOffs(85, 37).addBox(-3F, 20F, -4.5F, 6F, 3F, 7F);
        b.texOffs(15, 57).addBox(-2.5F, 22F, -5.5F, 5F, 2F, 2F);
        b.texOffs(0, 48).addBox(0F, 23F, -6.5F, 2F, 1F, 2F);
        return b;
    }

    static CubeListBuilder rightThigh() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(94, 57).addBox(-3F, 0F, -2F, 6F, 2F, 5F);
        b.texOffs(91, 66).addBox(-2.5F, 2F, -3.5F, 5F, 3F, 6F);
        b.texOffs(26, 51).addBox(-3F, 5F, -2F, 5F, 2F, 5F);
        b.texOffs(65, 4).addBox(-1.5F, 7F, -3F, 4F, 2F, 5F);
        b.texOffs(89, 15).addBox(-2.5F, 9F, -1.5F, 4F, 3F, 4F);
        b.texOffs(13, 21).addBox(-2F, 12F, -2F, 5F, 2F, 4F);
        b.texOffs(12, 74).addBox(-3.5F, 14F, -1.5F, 6F, 3F, 4F);
        b.texOffs(32, 44).addBox(-3F, 17F, -2.5F, 6F, 2F, 5F);
        b.texOffs(74, 54).addBox(-2.5F, 19F, -3F, 5F, 2F, 5F);
        b.texOffs(78, 82).addBox(-2F, 21F, -2.5F, 5F, 3F, 4F);
        b.texOffs(85, 11).addBox(-3F, 24F, -3F, 5F, 1F, 6F);
        b.texOffs(23, 69).addBox(2F, 4F, -0.5F, 1F, 2F, 3F);
        b.texOffs(95, 16).addBox(-3F, 9F, -0.5F, 1F, 1F, 3F);
        b.texOffs(49, 87).addBox(-3F, 16F, -2F, 1F, 3F, 2F);
        b.texOffs(10, 12).addBox(-0.5F, 3F, 2F, 2F, 1F, 2F);
        b.texOffs(122, 87).addBox(-2.5F, 18F, -3F, 1F, 2F, 1F);
        b.texOffs(166, 120).addBox(0F, 17F, 2F, 2F, 1F, 1F);
        b.texOffs(31, 82).addBox(-3F, 20F, -3.5F, 6F, 5F, 6F);
        b.texOffs(19, 68).addBox(-3F, 19F, -4.5F, 3F, 3F, 2F);
        return b;
    }

    static CubeListBuilder rightShin() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(114, 2).addBox(-1.5F, 1F, -1.8F, 4F, 2F, 3F);
        b.texOffs(43, 55).addBox(-2F, 3F, -1.8F, 4F, 2F, 3F);
        b.texOffs(11, 3).addBox(-2F, 5F, -2.8F, 3F, 2F, 5F);
        b.texOffs(75, 12).addBox(-3F, 7F, -2.8F, 5F, 3F, 5F);
        b.texOffs(27, 1).addBox(-2.5F, 10F, -2.3F, 5F, 2F, 4F);
        b.texOffs(90, 76).addBox(-2F, 12F, -1.8F, 5F, 2F, 3F);
        b.texOffs(100, 19).addBox(-2F, 14F, -1.8F, 4F, 3F, 4F);
        b.texOffs(22, 67).addBox(-2F, 17F, -2.3F, 5F, 3F, 5F);
        b.texOffs(29, 28).addBox(-2F, 20F, -1.8F, 4F, 1F, 3F);
        b.texOffs(104, 38).addBox(-1.5F, 11F, 1.5F, 1F, 1F, 1F);
        b.texOffs(26, 3).addBox(-2.5F, 10F, -0.5F, 1F, 1F, 2F);
        b.texOffs(82, 85).addBox(1.5F, 4F, -0.5F, 2F, 3F, 1F);
        b.texOffs(80, 67).addBox(-1F, 12F, 1.5F, 3F, 2F, 2F);
        b.texOffs(65, 37).addBox(-3F, 20F, -4.5F, 6F, 3F, 7F);
        b.texOffs(32, 43).addBox(-2.5F, 22F, -5.5F, 5F, 2F, 2F);
        b.texOffs(40, 34).addBox(-3F, 23F, -6.5F, 2F, 1F, 2F);
        return b;
    }

    static CubeListBuilder torso() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(70, 83).addBox(-5F, -3F, -3F, 10F, 3F, 7F);
        b.texOffs(4, 40).addBox(-5F, -5F, -3F, 10F, 2F, 6F);
        b.texOffs(71, 20).addBox(-5F, -7F, -3F, 11F, 2F, 6F);
        b.texOffs(3, 20).addBox(-6F, -9F, -3F, 11F, 2F, 7F);
        b.texOffs(12, 21).addBox(-6F, -12F, -3.2F, 13F, 3F, 8F);
        b.texOffs(11, 22).addBox(-6.5F, -14F, -4.2F, 13F, 2F, 8F);
        b.texOffs(66, 4).addBox(-7F, -16F, -4.2F, 14F, 2F, 8F);
        b.texOffs(68, 69).addBox(-7.5F, -18F, -4.2F, 16F, 2F, 9F);
        b.texOffs(72, 14).addBox(-9F, -21F, -4.2F, 17F, 3F, 8F);
        b.texOffs(5, 17).addBox(-9F, -23F, -4.7F, 19F, 2F, 10F);
        b.texOffs(0, 17).addBox(-9F, -25F, -3.7F, 18F, 2F, 8F);
        b.texOffs(197, 8).addBox(-10.5F, -19F, -3F, 2F, 3F, 3F);
        b.texOffs(212, 7).addBox(8.5F, -22F, -0.5F, 2F, 2F, 1F);
        b.texOffs(66, 89).addBox(5.5F, -24F, -5F, 1F, 2F, 1F);
        b.texOffs(65, 29).addBox(-10.5F, -18F, -0.5F, 2F, 1F, 2F);
        b.texOffs(33, 2).addBox(-2F, -16F, -6F, 1F, 2F, 2F);
        b.texOffs(43, 21).addBox(8.5F, -22F, -1.5F, 1F, 1F, 1F);
        b.texOffs(79, 28).addBox(-4.5F, -22F, 4F, 3F, 2F, 1F);
        b.texOffs(111, 28).addBox(8.5F, -11F, -3F, 2F, 1F, 2F);
        b.texOffs(221, 19).addBox(-9.5F, -21F, 2F, 1F, 2F, 2F);
        b.texOffs(95, 55).addBox(4F, -12F, 4F, 1F, 1F, 2F);
        b.texOffs(166, 116).addBox(3F, -16F, -5F, 1F, 3F, 1F);
        b.texOffs(238, 2).addBox(-6F, -23F, -5F, 3F, 2F, 1F);
        b.texOffs(207, 11).addBox(-6F, -15F, -5F, 2F, 1F, 1F);
        b.texOffs(169, 101).addBox(-5F, -14F, -5F, 1F, 1F, 1F);
        b.texOffs(156, 100).addBox(-6F, -12F, -5F, 3F, 3F, 1F);
        b.texOffs(171, 112).addBox(-7F, -22F, -5F, 3F, 3F, 1F);
        b.texOffs(3, 0).addBox(0F, -31F, -5.5F, 13F, 6F, 11F);
        b.texOffs(80, 4).addBox(-13F, -30F, -5F, 13F, 5F, 10F);
        b.texOffs(106, 79).addBox(11F, -29F, -4.5F, 3F, 3F, 8F);
        b.texOffs(7, 3).addBox(-14F, -28F, -4F, 3F, 3F, 7F);
        b.texOffs(69, 104).addBox(1F, -32F, 1F, 1F, 2F, 3F);
        b.texOffs(70, 105).addBox(-13F, -30F, -3F, 2F, 1F, 3F);
        b.texOffs(73, 121).addBox(4F, -31F, -2F, 2F, 1F, 1F);
        b.texOffs(143, 15).addBox(-6F, -32F, -5F, 3F, 3F, 3F);
        b.texOffs(140, 28).addBox(-10F, -30F, -4F, 1F, 1F, 2F);
        b.texOffs(144, 1).addBox(-6F, -30F, -5F, 2F, 1F, 1F);
        b.texOffs(107, 115).addBox(1F, -31F, 0F, 2F, 1F, 2F);
        b.texOffs(42, 73).addBox(9F, -32F, -3F, 2F, 2F, 3F);
        b.texOffs(2, 75).addBox(-13F, -30F, -2F, 1F, 1F, 3F);
        b.texOffs(134, 29).addBox(-4F, -30F, -1F, 1F, 1F, 1F);
        b.texOffs(81, 107).addBox(3F, -31F, 2F, 3F, 1F, 2F);
        b.texOffs(138, 16).addBox(0F, -31F, 1F, 3F, 1F, 3F);
        b.texOffs(3, 16).addBox(8F, -32F, -2F, 3F, 2F, 2F);
        b.texOffs(168, 11).addBox(-14F, -32F, 0F, 1F, 3F, 3F);
        b.texOffs(113, 110).addBox(10F, -25F, 5.2F, 1F, 7F, 1F);
        b.texOffs(67, 117).addBox(-11F, -25F, 5.2F, 1F, 5F, 1F);
        b.texOffs(132, 17).addBox(10F, -25F, 5.2F, 1F, 10F, 1F);
        b.texOffs(122, 97).addBox(-12F, -25F, 5.2F, 1F, 10F, 1F);
        b.texOffs(180, 22).addBox(12F, -25F, -6.2F, 1F, 4F, 1F);
        b.texOffs(174, 22).addBox(-11F, -25F, 5.2F, 1F, 7F, 1F);
        b.texOffs(71, 115).addBox(-10F, -25F, -6.2F, 1F, 7F, 1F);
        b.texOffs(138, 15).addBox(-11F, -25F, 5.2F, 1F, 6F, 1F);
        b.texOffs(184, 2).addBox(11F, -25F, -6.2F, 1F, 6F, 1F);
        b.texOffs(2, 36).addBox(-6.5F, -28F, 3F, 12F, 3F, 4F);
        b.texOffs(20, 4).addBox(-5F, -25F, 3.5F, 11F, 2F, 4F);
        b.texOffs(82, 9).addBox(-4.5F, -23F, 3.5F, 10F, 3F, 4F);
        b.texOffs(91, 90).addBox(-5F, -20F, 3.5F, 10F, 3F, 3F);
        b.texOffs(13, 36).addBox(-4F, -17F, 4.5F, 9F, 2F, 3F);
        b.texOffs(139, 19).addBox(3.5F, -19F, 3F, 1F, 1F, 2F);
        b.texOffs(77, 121).addBox(1F, -27F, 7F, 1F, 3F, 2F);
        b.texOffs(173, 16).addBox(-7.5F, -22F, 4.5F, 2F, 3F, 3F);
        b.texOffs(159, 14).addBox(-7.5F, -22F, 6F, 2F, 3F, 1F);
        b.texOffs(156, 11).addBox(-3F, -25F, 4F, 3F, 3F, 1F);
        b.texOffs(2, 89).addBox(1F, -33F, -3F, 2F, 2F, 2F);
        b.texOffs(3, 2).addBox(-4F, -33F, -1F, 2F, 2F, 2F);
        b.texOffs(115, 6).addBox(1F, -33F, -1F, 2F, 2F, 2F);
        b.texOffs(72, 48).addBox(-4F, -33F, 0F, 2F, 2F, 2F);
        b.texOffs(70, 60).addBox(-1F, -33F, -2F, 2F, 2F, 2F);
        return b;
    }

    static CubeListBuilder neck() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(27, 14).addBox(-2F, -2F, -2F, 4F, 2F, 4F);
        b.texOffs(112, 84).addBox(-1.5F, -4F, -3F, 3F, 2F, 5F);
        return b;
    }

    static CubeListBuilder head() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(192, 32).addBox(-7F, -11F, -7F, 14F, 11F, 14F);
        b.texOffs(89, 69).addBox(5F, -11F, 3F, 2F, 1F, 4F);
        b.texOffs(44, 12).addBox(6.5F, -6F, 1F, 1F, 3F, 4F);
        b.texOffs(73, 5).addBox(6.5F, -8F, 3F, 1F, 3F, 3F);
        b.texOffs(97, 7).addBox(-7.5F, -3F, 2F, 1F, 4F, 3F);
        b.texOffs(68, 20).addBox(6.5F, -4F, 1F, 1F, 2F, 3F);
        b.texOffs(41, 57).addBox(-7.5F, -3F, 2F, 1F, 2F, 3F);
        b.texOffs(104, 103).addBox(4F, -12F, -2F, 2F, 2F, 2F);
        b.texOffs(76, 20).addBox(-2F, -13F, -1F, 2F, 3F, 4F);
        b.texOffs(76, 16).addBox(-7.5F, -8F, 1F, 1F, 2F, 4F);
        b.texOffs(108, 37).addBox(-6.5F, -15F, -1.5F, 3F, 4F, 3F);
        b.texOffs(107, 44).addBox(-7F, -18F, -1F, 2.5F, 3F, 2.5F);
        b.texOffs(194, 111).addBox(-6.5F, -20F, -0.5F, 2F, 2F, 2F);
        b.texOffs(96, 36).addBox(-5.5F, -21F, 0F, 1F, 1F, 1F);
        return b;
    }

    static CubeListBuilder jaw() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(192, 64).addBox(-6.5F, 0F, -11F, 13F, 3F, 12F);
        return b;
    }

    static CubeListBuilder censor() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(0, 96).addBox(-8F, -8F, -0.5F, 16F, 16F, 1F);
        return b;
    }

    static CubeListBuilder leftArm() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(30, 3).addBox(-4F, -4F, -4F, 8F, 6F, 8F);
        b.texOffs(153, 4).addBox(-2.5F, -6F, -3F, 5F, 2F, 6F);
        b.texOffs(107, 97).addBox(0F, -7F, -2F, 2F, 1F, 3F);
        b.texOffs(3, 4).addBox(-2.5F, 2F, -3.5F, 5F, 2F, 7F);
        b.texOffs(5, 35).addBox(-3F, 4F, -3F, 7F, 2F, 6F);
        b.texOffs(102, 7).addBox(-3F, 6F, -3F, 6F, 2F, 6F);
        b.texOffs(86, 36).addBox(-3.5F, 8F, -3.5F, 6F, 2F, 6F);
        b.texOffs(13, 70).addBox(-3.5F, 10F, -3.5F, 6F, 2F, 6F);
        b.texOffs(85, 9).addBox(-2.5F, 12F, -2.5F, 5F, 2F, 5F);
        b.texOffs(6, 57).addBox(-2.5F, 14F, -2.5F, 6F, 2F, 5F);
        b.texOffs(38, 11).addBox(-2.5F, 16F, -3.5F, 5F, 2F, 6F);
        b.texOffs(7, 14).addBox(-2F, 18F, -2.5F, 4F, 2F, 5F);
        b.texOffs(55, 20).addBox(2.5F, 8F, 0F, 2F, 2F, 1F);
        b.texOffs(81, 91).addBox(-3.5F, 7F, -0.5F, 1F, 1F, 1F);
        b.texOffs(108, 79).addBox(2.5F, 10F, 0.5F, 2F, 3F, 2F);
        b.texOffs(37, 73).addBox(-1.5F, 12F, -4.5F, 1F, 2F, 2F);
        b.texOffs(178, 102).addBox(2.5F, 5F, 0.5F, 1F, 1F, 2F);
        b.texOffs(75, 17).addBox(-3.5F, 18F, -3.5F, 7F, 5F, 7F);
        b.texOffs(93, 49).addBox(0F, 19F, 2.5F, 2F, 3F, 2F);
        return b;
    }

    static CubeListBuilder leftForearm() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(6, 10).addBox(-2.5F, 1F, -2.5F, 5F, 2F, 5F);
        b.texOffs(72, 80).addBox(-2F, 3F, -2F, 5F, 3F, 4F);
        b.texOffs(71, 1).addBox(-2.5F, 6F, -2.5F, 5F, 2F, 5F);
        b.texOffs(35, 11).addBox(-1F, 8F, -2.5F, 3F, 3F, 4F);
        b.texOffs(100, 18).addBox(-2F, 11F, -1.5F, 4F, 2F, 4F);
        b.texOffs(15, 21).addBox(-1.5F, 13F, -1.5F, 3F, 2F, 3F);
        b.texOffs(44, 2).addBox(-2.5F, 9F, -4F, 2F, 2F, 2F);
        b.texOffs(66, 79).addBox(-2F, 3F, 2F, 1F, 1F, 2F);
        b.texOffs(79, 51).addBox(-0.5F, 11F, -4F, 1F, 3F, 2F);
        b.texOffs(72, 83).addBox(-1F, 4F, -3F, 2F, 3F, 1F);
        b.texOffs(150, 52).addBox(-3F, 15F, -3F, 6F, 3F, 6F);
        b.texOffs(72, 19).addBox(-2.5F, 18F, -2.5F, 5F, 4F, 5F);
        return b;
    }

    static CubeListBuilder leftHand() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(100, 37).addBox(-3F, 0F, -2F, 6F, 3F, 4F);
        b.texOffs(17, 15).addBox(-3.5F, 2F, -2.5F, 7F, 3F, 5F);
        b.texOffs(169, 92).addBox(-3F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(185, 81).addBox(-1.4F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(186, 80).addBox(0.2F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(139, 84).addBox(1.8F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(185, 83).addBox(-3.3F, 1F, -2.5F, 1F, 5F, 1F);
        return b;
    }

    static CubeListBuilder leftFingers() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(181, 71).addBox(-2.75F, 0F, -1.5F, 1F, 2F, 1F);
        b.texOffs(151, 66).addBox(-2.75F, 2F, -1.5F, 1F, 3F, 1F);
        b.texOffs(149, 67).addBox(-2.75F, 5F, -1.75F, 1F, 3F, 1F);
        b.texOffs(134, 72).addBox(-2.75F, 8F, -2.25F, 1F, 1F, 1F);
        b.texOffs(176, 80).addBox(-1.25F, 0F, -1.5F, 1F, 2F, 1F);
        b.texOffs(151, 72).addBox(-1.25F, 2F, -1.5F, 1F, 2F, 1F);
        b.texOffs(179, 76).addBox(-1.25F, 4F, -2F, 1F, 2F, 1F);
        b.texOffs(146, 76).addBox(-1.25F, 6F, -2F, 1F, 1F, 1F);
        b.texOffs(156, 81).addBox(0.25F, 0F, -1.5F, 1F, 2F, 1F);
        b.texOffs(164, 86).addBox(0.25F, 2F, -1.5F, 1F, 2F, 1F);
        b.texOffs(143, 71).addBox(0.25F, 4F, -1.75F, 1F, 3F, 1F);
        b.texOffs(165, 85).addBox(0.25F, 7F, -2.25F, 1F, 1F, 1F);
        b.texOffs(145, 77).addBox(1.75F, 0F, -1.5F, 1F, 3F, 1F);
        b.texOffs(186, 70).addBox(1.75F, 3F, -1.5F, 1F, 3F, 1F);
        b.texOffs(177, 88).addBox(1.75F, 6F, -1.5F, 1F, 1F, 1F);
        return b;
    }

    static CubeListBuilder rightArm() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(21, 71).addBox(-4F, -4F, -4F, 8F, 6F, 8F);
        b.texOffs(138, 12).addBox(-4.5F, -6F, -3F, 5F, 2F, 6F);
        b.texOffs(100, 124).addBox(-4F, -7F, -2F, 2F, 1F, 3F);
        b.texOffs(100, 32).addBox(-3F, 2F, -3F, 6F, 3F, 7F);
        b.texOffs(20, 37).addBox(-2.5F, 5F, -3F, 5F, 2F, 6F);
        b.texOffs(66, 45).addBox(-4F, 7F, -4F, 7F, 2F, 7F);
        b.texOffs(7, 3).addBox(-3F, 9F, -2F, 6F, 2F, 5F);
        b.texOffs(38, 18).addBox(-3F, 11F, -2.5F, 6F, 2F, 5F);
        b.texOffs(26, 0).addBox(-2.5F, 13F, -1.5F, 5F, 2F, 4F);
        b.texOffs(29, 23).addBox(-2.5F, 15F, -3F, 5F, 3F, 5F);
        b.texOffs(105, 46).addBox(-2.5F, 18F, -3.5F, 5F, 2F, 6F);
        b.texOffs(246, 24).addBox(2.5F, 13F, 0F, 1F, 1F, 2F);
        b.texOffs(230, 16).addBox(0.5F, 13F, -3.5F, 1F, 3F, 1F);
        b.texOffs(43, 87).addBox(-3.5F, 14F, -2F, 1F, 3F, 2F);
        b.texOffs(79, 40).addBox(-1F, 15F, 2.5F, 2F, 2F, 1F);
        b.texOffs(46, 66).addBox(0F, 12F, -4.5F, 2F, 3F, 2F);
        b.texOffs(35, 5).addBox(-3.5F, 18F, -3.5F, 7F, 5F, 7F);
        b.texOffs(77, 32).addBox(-2F, 19F, 2.5F, 2F, 3F, 2F);
        return b;
    }

    static CubeListBuilder rightForearm() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(43, 23).addBox(-2F, 1F, -2F, 4F, 3F, 4F);
        b.texOffs(14, 16).addBox(-1.5F, 4F, -3.5F, 4F, 3F, 6F);
        b.texOffs(81, 64).addBox(-2F, 7F, -2.5F, 4F, 3F, 6F);
        b.texOffs(70, 2).addBox(-2F, 10F, -2F, 4F, 2F, 4F);
        b.texOffs(110, 46).addBox(-1.5F, 12F, -2F, 3F, 2F, 4F);
        b.texOffs(103, 59).addBox(-2F, 14F, -2F, 3F, 1F, 4F);
        b.texOffs(197, 27).addBox(2F, 8F, -0.5F, 1F, 3F, 2F);
        b.texOffs(108, 29).addBox(-2F, 5F, 2F, 1F, 1F, 2F);
        b.texOffs(24, 72).addBox(-3F, 7F, -1.5F, 1F, 3F, 3F);
        b.texOffs(89, 8).addBox(2F, 8F, -2F, 1F, 3F, 3F);
        b.texOffs(132, 38).addBox(-3F, 15F, -3F, 6F, 3F, 6F);
        b.texOffs(84, 70).addBox(-2.5F, 18F, -2.5F, 5F, 4F, 5F);
        return b;
    }

    static CubeListBuilder rightHand() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(66, 41).addBox(-3F, 0F, -2F, 6F, 3F, 4F);
        b.texOffs(29, 11).addBox(-3.5F, 2F, -2.5F, 7F, 3F, 5F);
        b.texOffs(170, 86).addBox(-3F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(178, 67).addBox(-1.4F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(157, 83).addBox(0.2F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(159, 83).addBox(1.8F, 4.5F, -2.8F, 1.2F, 1F, 1.2F);
        b.texOffs(129, 80).addBox(2.3F, 1F, -2.5F, 1F, 5F, 1F);
        return b;
    }

    static CubeListBuilder rightFingers() {
        CubeListBuilder b = CubeListBuilder.create();
        b.texOffs(139, 76).addBox(-2.75F, 0F, -1.5F, 1F, 2F, 1F);
        b.texOffs(129, 71).addBox(-2.75F, 2F, -1.5F, 1F, 3F, 1F);
        b.texOffs(134, 69).addBox(-2.75F, 5F, -1.5F, 1F, 2F, 1F);
        b.texOffs(172, 84).addBox(-2.75F, 7F, -2F, 1F, 3F, 1F);
        b.texOffs(150, 66).addBox(-1.25F, 0F, -1.5F, 1F, 3F, 1F);
        b.texOffs(167, 69).addBox(-1.25F, 3F, -1.75F, 1F, 3F, 1F);
        b.texOffs(165, 67).addBox(-1.25F, 6F, -1.75F, 1F, 2F, 1F);
        b.texOffs(134, 84).addBox(-1.25F, 8F, -2F, 1F, 2F, 1F);
        b.texOffs(152, 67).addBox(0.25F, 0F, -1.5F, 1F, 3F, 1F);
        b.texOffs(186, 70).addBox(0.25F, 3F, -1.75F, 1F, 3F, 1F);
        b.texOffs(144, 87).addBox(0.25F, 6F, -1.75F, 1F, 1F, 1F);
        b.texOffs(171, 90).addBox(1.75F, 0F, -1.5F, 1F, 2F, 1F);
        b.texOffs(173, 65).addBox(1.75F, 2F, -2F, 1F, 3F, 1F);
        b.texOffs(151, 90).addBox(1.75F, 5F, -2.5F, 1F, 2F, 1F);
        return b;
    }

    private HollowGodShape() {}
}
