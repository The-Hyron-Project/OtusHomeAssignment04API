import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import org.dto.LoginDto;
import org.dto.WishlistDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.objects.Login;
import org.objects.User;
import org.objects.Wishlist;
import org.services.AuthApi;
import org.services.UserApi;
import org.services.WishlistApi;
import org.springconfiguration.TestConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import io.qameta.allure.Allure;

@DisplayName("Тесты первой группы.")
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class FirstGroupTests {

  @Autowired
  @Qualifier("authorizationUserDto")
  LoginDto loginDto;

  @Autowired
  AuthApi authApi;

  @Autowired
  UserApi userApi;

  @Autowired
  WishlistApi wishlistApi;

  @Autowired
  @Qualifier("authorizationUserWishlistDto")
  WishlistDto wishlistDto;

  Login login;
  User user;
  Wishlist wishlist;
  Wishlist editedWishlist;

  private String idIsEmptyMessage = "Идентификатор пуст";
  private String idDiffersMessage = "Идентификатор отличается";
  private String titleDiffersMessage = "Заголовок отличается";
  private String desciptionDiffersMessage = "Описание отличается";
  private String usernameDiffersMessage = "Имя пользователя отличается";
  private String emailDiffersMessage = "Почта пользователя отличается";
  private String gistlistNotEmptyMessage = "Список подарков не пустой";
  private String gistlistNotPresentMessage = "Список подарков отсустствует в списке";
  private String gistlistNoDeletedMessage = "Список подарков не удалён";
  private String gistlistDiffersMessage = "Списоки подарков отличаются";
  private String gistlistCreatedMessage = "Список подарков создался";
  private String emptySpace = "";
  private String wishlistDescriptionWithNoTitle = "Описание списка без названия";

  private int forbiddenResponseCode = 403;


  //  Данный тест проверяет возможность создания списка подарков
  @DisplayName("Данный тест проверяет возможность создания списка подарков.")
  @Test
  public void CreateAndFindWishlist01Test() {
    Allure.step("Авторизовываемся", () -> {
      login = authApi.authorize(loginDto);
      user = userApi.getCurrentUser(login);
    });

    try {
      Allure.step("Получаем вишлист и проверяем, что он соответствует ожидаемому", () -> {
        wishlist = wishlistApi.createWishlistWithReturnValue(login, wishlistDto);
        assertSoftly(softly -> {
          softly.assertThat(wishlist.getId()).as(idIsEmptyMessage).isNotNull();
          softly.assertThat(wishlist.getTitle()).as(titleDiffersMessage)
              .isEqualTo(wishlistDto.getTitle());
          softly.assertThat(wishlist.getDescription()).as(desciptionDiffersMessage)
              .isEqualTo(wishlistDto.getDescription());
          softly.assertThat(wishlist.getOwner().getUsername()).as(usernameDiffersMessage)
              .isEqualTo(user.getUsername());
  //        softly.assertThat(wishlist.getOwner().getEmail()).as(emailDiffersMessage).isEqualTo
  //        (user.getEmail());
          softly.assertThat(wishlist.getGifts()).as(gistlistNotEmptyMessage).isNullOrEmpty();

          assertThat(wishlistApi.getUserWishlistsWithReturnValue(login, user))
              .as(gistlistNotPresentMessage).contains(wishlist);
        });
      });

    } finally {
      Allure.step("Удаляем вишлист и проверяем, что он удалился", () -> {
        wishlistApi.deleteWishlist(login, wishlist);

        assertThat(wishlistApi.getUserWishlistsWithReturnValue(login, user))
            .as(gistlistNoDeletedMessage).doesNotContain(wishlist);
      });
    }
  }

  //  Данный тест проверяет возможность создания и изменения списка подарков
  @DisplayName("Данный тест проверяет возможность создания и изменения списка подарков.")
  @Test
  public void CreateAndChangeWishlist02Test(@Autowired @Qualifier(
      "authorizationUserWishlistEditedDto") WishlistDto editedWishlistDto) {

    Allure.step("Авторизовываеся", () -> {
      login = authApi.authorize(loginDto);
      user = userApi.getCurrentUser(login);
    });

    try {
      Allure.step("Получаем вишлист и проверяем, что он соответствует ожидаемому", () -> {
        wishlist = wishlistApi.createWishlistWithReturnValue(login, wishlistDto);
        assertSoftly(softly -> {
          softly.assertThat(wishlist.getId()).as(idIsEmptyMessage).isNotNull();
          softly.assertThat(wishlist.getTitle())
              .as(titleDiffersMessage).isEqualTo(wishlistDto.getTitle());
          softly.assertThat(wishlist.getDescription())
              .as(desciptionDiffersMessage).isEqualTo(wishlistDto.getDescription());
          softly.assertThat(wishlist.getOwner().getUsername())
              .as(usernameDiffersMessage).isEqualTo(user.getUsername());
//        softly.assertThat(wishlist.getOwner().getEmail()).as(emailDiffersMessage).isEqualTo
//        (user.getEmail());
          softly.assertThat(wishlist.getGifts()).as(gistlistNotEmptyMessage).isNullOrEmpty();

          assertThat(wishlistApi.getWishlistById(login, wishlist))
              .as(gistlistDiffersMessage).isEqualTo(wishlist);
        });
      });

      Allure.step("Редактируем вишлист и проверяем, что изменения сохранились", () -> {
        editedWishlist = wishlistApi.editWishlist(login, wishlist, editedWishlistDto);
        assertSoftly(softly -> {
          softly.assertThat(editedWishlist.getId())
              .as(idDiffersMessage).isEqualTo(wishlist.getId());
          softly.assertThat(editedWishlist.getTitle())
              .as(titleDiffersMessage).isEqualTo(editedWishlistDto.getTitle());
          softly.assertThat(editedWishlist.getDescription())
              .as(desciptionDiffersMessage).isEqualTo(editedWishlistDto.getDescription());
          softly.assertThat(editedWishlist.getOwner().getUsername())
              .as(usernameDiffersMessage).isEqualTo(user.getUsername());
  //        softly.assertThat(editedWishlist.getOwner().getEmail()).as(emailDiffersMessage)
  //        .isEqualTo(user.getEmail());
          softly.assertThat(editedWishlist.getGifts()).as(gistlistNotEmptyMessage).isNullOrEmpty();

          assertThat(wishlistApi.getUserWishlistsWithReturnValue(login, user))
              .as(gistlistNotPresentMessage).contains(editedWishlist);
        });
      });

    } finally {
      Allure.step("Удаляем вишлисты и проверяем, что они удалились", () -> {
        wishlistApi.deleteWishlist(login, wishlist);
        wishlistApi.deleteWishlist(login, editedWishlist);

        assertSoftly(softly -> {
          assertThat(wishlistApi.getUserWishlistsWithReturnValue(login, user))
              .as(gistlistNoDeletedMessage).doesNotContain(wishlist);
          assertThat(wishlistApi.getUserWishlistsWithReturnValue(login, user))
              .as(gistlistNoDeletedMessage).doesNotContain(editedWishlist);
        });
      });
    }
  }

  //  Данный тест проверяет невозможность создания списка подарков без авторизации
  @DisplayName("Данный тест проверяет невозможность создания списка подарков без авторизации.")
  @Test
  public void CreateWishlistNoAuthNegativeTest() {
    Allure.step("Пробуем создать список подарков без авторизации", () -> {
      assertThat(wishlistApi.createWishlist(Login.builder().token(emptySpace).build(), wishlistDto)
          .extract().statusCode()).as(gistlistCreatedMessage).isEqualTo(forbiddenResponseCode);
    });

  }

  //  Данный тест проверяет невозможность создания списка подарков без названия
  @DisplayName("Данный тест проверяет невозможность создания списка подарков без названия.")
  @Test
  public void CreateWishlistNoTitleNegativeTest() {
    Allure.step("Пробуем создать список подарков без названия", () -> {
      assertThat(wishlistApi.createWishlist(authApi.authorize(loginDto), WishlistDto.builder()
          .description(wishlistDescriptionWithNoTitle).build()).extract().statusCode())
          .as(gistlistCreatedMessage).isEqualTo(forbiddenResponseCode);
    });
  }
}
