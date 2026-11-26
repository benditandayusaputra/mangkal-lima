package id.mangkal.scoring;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ProductType {
    KOPI,
    MINUMAN,
    JAJANAN,
    MAKANAN_BERAT,
    BUAH,
    LAINNYA
}
