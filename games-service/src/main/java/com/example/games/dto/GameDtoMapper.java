package com.example.games.dto;

import com.example.games.entity.Game;
import com.example.games.entity.GameDetails;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GameDtoMapper {

    private final JsonMapper objectMapper = JsonMapper.builder().build();

    public GameListItemDto toCatalogDto(Game game, GameDetails details) {
        JsonNode root = null;
        if (details != null && details.getAllGameInformation() != null) {
            try {
                root = objectMapper.readTree(details.getAllGameInformation());
            } catch (Exception e) {
                root = null;
            }
        }
        if (root == null || root.isMissingNode() || root.isNull()) {
            root = objectMapper.createObjectNode();
        }

        JsonNode po = root.path("price_overview");
        JsonNode mc = root.path("metacritic");
        JsonNode plat = root.path("platforms");

        return new GameListItemDto(
                game.getAppid(),
                game.getGameName(),
                text(details, root, "header_image"),
                bool(root, "is_free"),
                priceOverview(po),
                genres(root),
                new MetacriticDto(integer(mc, "score"), text(mc, "url")),
                new PlatformsDto(bool(plat, "windows"), bool(plat, "mac"), bool(plat, "linux")),
                null
        );
    }

    public GameDetailDto toDetailDto(Game game, GameDetails details) {
        JsonNode root = null;
        if (details != null && details.getAllGameInformation() != null) {
            try {
                root = objectMapper.readTree(details.getAllGameInformation());
            } catch (Exception e) {
                root = null;
            }
        }
        if (root == null || root.isMissingNode() || root.isNull()) {
            return emptyDetail(game.getAppid(), game.getGameName());
        }

        JsonNode mc = root.path("metacritic");
        JsonNode rd = root.path("release_date");
        JsonNode si = root.path("support_info");
        JsonNode cd = root.path("content_descriptors");
        JsonNode po = root.path("price_overview");
        JsonNode rec = root.path("recommendations");
        JsonNode plat = root.path("platforms");

        return new GameDetailDto(
                text(root, "type"),
                game.getAppid(),
                text(root, "name"),
                text(root, "header_image"),
                text(root, "background"),
                text(root, "background_raw"),
                new ReleaseDateDto(text(rd, "date"), bool(rd, "coming_soon")),
                integer(root, "required_age"),
                text(root, "short_description"),
                text(root, "about_the_game"),
                text(root, "detailed_description"),
                requirement(root, "pc_requirements"),
                requirement(root, "mac_requirements"),
                requirement(root, "linux_requirements"),
                screenshots(root),
                strings(root, "developers"),
                strings(root, "publishers"),
                text(root, "website"),
                new SupportInfoDto(text(si, "url"), text(si, "email")),
                categories(root),
                contentDescriptors(cd),
                integers(root, "packages"),
                packageGroups(root),
                ratings(root.path("ratings")),
                new RecommendationsDto(integer(rec, "total")),
                text(root, "supported_languages"),
                bool(root, "is_free"),
                priceOverview(po),
                genres(root),
                new MetacriticDto(integer(mc, "score"), text(mc, "url")),
                new PlatformsDto(bool(plat, "windows"), bool(plat, "mac"), bool(plat, "linux")),
                null
        );
    }

    private GameDetailDto emptyDetail(Long appid, String name) {
        return new GameDetailDto(
                "game", appid, name == null ? "" : name, "", "", "",
                new ReleaseDateDto("", false), 0, "", "", "",
                new RequirementDto("", ""), new RequirementDto("", ""), new RequirementDto("", ""),
                List.of(), List.of(), List.of(), "", new SupportInfoDto("", ""),
                List.of(), new ContentDescriptorsDto(List.of(), ""), List.of(), List.of(),
                Map.of(), new RecommendationsDto(0), "", false, null,
                List.of(), new MetacriticDto(0, ""), new PlatformsDto(false, false, false), null
        );
    }

    private String text(JsonNode node, String field) {
        JsonNode n = node.path(field);
        if (n == null || n.isMissingNode() || n.isNull()) {
            return "";
        }
        return n.asText("");
    }

    private String text(GameDetails details, JsonNode root, String field) {
        if ("header_image".equals(field)) {
            String v = text(root, field);
            if (!v.isEmpty()) {
                return v;
            }
            return details != null ? details.getHeaderImageUrl() == null ? "" : details.getHeaderImageUrl() : "";
        }
        return text(root, field);
    }

    private Boolean bool(JsonNode node, String field) {
        JsonNode n = node.path(field);
        if (n == null || n.isMissingNode() || n.isNull()) {
            return null;
        }
        return n.asBoolean();
    }

    private Integer integer(JsonNode node, String field) {
        JsonNode n = node.path(field);
        if (n == null || n.isMissingNode() || n.isNull()) {
            return null;
        }
        return n.isNumber() ? n.asInt() : null;
    }

    private RequirementDto requirement(JsonNode node, String field) {
        JsonNode req = node.path(field);
        return new RequirementDto(text(req, "minimum"), text(req, "recommended"));
    }

    private List<ScreenshotDto> screenshots(JsonNode node) {
        JsonNode arr = node.path("screenshots");
        List<ScreenshotDto> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode s : arr) {
            list.add(new ScreenshotDto(
                    integer(s, "id"), text(s, "path_thumbnail"), text(s, "path_full")));
        }
        return list;
    }

    private List<String> strings(JsonNode node, String field) {
        JsonNode arr = node.path(field);
        List<String> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode s : arr) {
            list.add(s.asText(""));
        }
        return list;
    }

    private List<Integer> integers(JsonNode node, String field) {
        JsonNode arr = node.path(field);
        List<Integer> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode n : arr) {
            list.add(n.isNumber() ? n.asInt() : null);
        }
        return list;
    }

    private List<GenreDto> genres(JsonNode node) {
        JsonNode arr = node.path("genres");
        List<GenreDto> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode g : arr) {
            list.add(new GenreDto(text(g, "id"), text(g, "description")));
        }
        return list;
    }

    private List<GenreDto> categories(JsonNode node) {
        JsonNode arr = node.path("categories");
        List<GenreDto> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode c : arr) {
            list.add(new GenreDto(text(c, "id"), text(c, "description")));
        }
        return list;
    }

    private ContentDescriptorsDto contentDescriptors(JsonNode cd) {
        List<Integer> ids = new ArrayList<>();
        JsonNode idArr = cd.path("ids");
        if (!idArr.isMissingNode() && !idArr.isNull() && idArr.isArray()) {
            for (JsonNode n : idArr) {
                ids.add(n.isNumber() ? n.asInt() : null);
            }
        }
        return new ContentDescriptorsDto(ids, text(cd, "notes"));
    }

    private List<PackageGroupDto> packageGroups(JsonNode node) {
        JsonNode arr = node.path("package_groups");
        List<PackageGroupDto> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode pg : arr) {
            list.add(new PackageGroupDto(
                    text(pg, "name"), text(pg, "title"), text(pg, "selection_text"),
                    packageSubs(pg.path("subs"))));
        }
        return list;
    }

    private List<PackageSubDto> packageSubs(JsonNode arr) {
        List<PackageSubDto> list = new ArrayList<>();
        if (arr.isMissingNode() || arr.isNull() || !arr.isArray()) {
            return list;
        }
        for (JsonNode s : arr) {
            list.add(new PackageSubDto(
                    integer(s, "packageid"), text(s, "option_text"),
                    bool(s, "is_free_license"), integer(s, "percent_savings"),
                    integer(s, "price_in_cents_with_discount")));
        }
        return list;
    }

    private Map<String, RatingBoardDto> ratings(JsonNode ratingsNode) {
        Map<String, RatingBoardDto> map = new LinkedHashMap<>();
        if (ratingsNode == null || ratingsNode.isMissingNode() || ratingsNode.isNull()
                || !(ratingsNode instanceof ObjectNode)) {
            return map;
        }
        ObjectNode ratings = (ObjectNode) ratingsNode;
        ratings.properties().forEach(entry -> {
            JsonNode v = entry.getValue();
            map.put(entry.getKey(), new RatingBoardDto(
                    text(v, "rating"), text(v, "banned"), text(v, "descriptors"),
                    text(v, "required_age"), text(v, "use_age_gate"), text(v, "rating_generated")));
        });
        return map;
    }

    private PriceOverviewDto priceOverview(JsonNode po) {
        if (po == null || po.isMissingNode() || po.isNull()) {
            return null;
        }
        return new PriceOverviewDto(
                integer(po, "final"), integer(po, "initial"),
                text(po, "currency"), text(po, "final_formatted"),
                integer(po, "discount_percent"), text(po, "initial_formatted"));
    }
}
