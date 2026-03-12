import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import {
  faHome,
  faUser,
  faSignOutAlt,
} from "@fortawesome/free-solid-svg-icons";
import LoadingLink from "../../common/links/LoadingLink";
import CustomButton from "../../common/button/custom-button/Custom-Button";
import { useTranslation } from "react-i18next";
import { useAppSelector, useAppDispatch } from "../../../redux/hooks"; // Adjust path
import { logout } from "../../../redux/slices/authSlice"; // Adjust path
import { useEffect, useState } from "react";
import { toast } from "react-toastify";
import "./header.scss";
import { Button } from "react-bootstrap";

function Header() {
  const { t } = useTranslation();
  const dispatch = useAppDispatch();
  const { user } = useAppSelector((state) => state.auth);
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const handleLogout = async () => {
    console.log("Starting logout process...");
    try {
      const resultAction = await dispatch(logout());
      console.log("Logout result:", resultAction);
      if (logout.fulfilled.match(resultAction)) {
        toast.success(t("Đăng xuất thành công!"), {
          position: "top-right",
          autoClose: 2000,
        });
        setIsDropdownOpen(false);
        setTimeout(() => {
          console.log("Reloading page...");
          window.location.reload();
        }, 2000);
      } else {
        toast.error(t("Đăng xuất thất bại!"), {
          position: "top-right",
          autoClose: 3000,
        });
      }
    } catch (error) {
      console.error("Logout error:", error);
      toast.error(t("Đăng xuất thất bại!"), {
        position: "top-right",
        autoClose: 3000,
      });
    }
  };

  useEffect(() => {
    console.log(user);
  }, [user]);

  return (
    <header className="header">
      <div className="header__logo">
        <img src={`${import.meta.env.VITE_ASSETS_URL}/assets/images/header_logo.png`} alt="logo" />
      </div>

      <nav className="header__nav">
        <ul className="header__nav-list">
          <li className="header__nav-item">
            <div className="header__nav-item-home">
              <FontAwesomeIcon className="header__nav-icon" icon={faHome} />
              <LoadingLink to="/" className="header__nav-link">
                {t("header.home")}
              </LoadingLink>
            </div>
          </li>
          <li className="header__nav-item">
            <LoadingLink to="/course" className="header__nav-link">
              {t("header.course")}
            </LoadingLink>
          </li>
          <li className="header__nav-item">
            <LoadingLink to="/tests" className="header__nav-link">
              {t("header.test")}
            </LoadingLink>
          </li>
          <li className="header__nav-item">
            <LoadingLink to="/support" className="header__nav-link">
              {t("header.support")}
            </LoadingLink>
          </li>

          {user ? (
            <li className="header__nav-item header__user-dropdown">
              <div
                className="header__user-toggle"
                onClick={() => setIsDropdownOpen(!isDropdownOpen)}
              >
                <FontAwesomeIcon icon={faUser} className="header__user-icon" />
                <span className="header__username">{user.fullName}</span>
              </div>

              {isDropdownOpen && (
                <div className="header__dropdown-menu">
                  <LoadingLink
                    to={`/profile/${user?.accountId}`}
                    className="header__dropdown-item"
                    onClick={() => setIsDropdownOpen(false)}
                  >
                    {t("Trang cá nhân")}
                  </LoadingLink>
                  <Button
                    className="header__dropdown-item header__logout-btn"
                    onClick={handleLogout}
                  >
                    <FontAwesomeIcon icon={faSignOutAlt} />
                    <span>{t("Đăng xuất")}</span>
                  </Button>
                </div>
              )}
            </li>
          ) : (
            <>
              <div className="vl"></div>
              <li className="header__nav-item">
                <CustomButton
                  height="36px"
                  border="none"
                  borderRadius="5px"
                  backgroundColor="#ffc104"
                  title={t("header.login")}
                  to="/login"
                  className="header__nav-item-login"
                />
              </li>
              <li className="header__nav-item">
                <div className="header__nav-item-register">
                  <LoadingLink to="/register" className="header__nav-link">
                    {t("header.register")}
                  </LoadingLink>
                </div>
              </li>
            </>
          )}
        </ul>
      </nav>
    </header>
  );
}

export default Header;
