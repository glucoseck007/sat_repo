import type React from "react"
import "./footer.scss"
import { useTranslation } from "react-i18next"
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import { faFacebook, faLinkedin, faReddit, faXTwitter } from "@fortawesome/free-brands-svg-icons";

const Footer: React.FC = () => {

    const { t } = useTranslation();

  return (
    <footer className="footer">
      <div className="footer-content">
        <div className="footer-logo">
          <img src={`${import.meta.env.VITE_ASSETS_URL}/assets/images/header_logo.png`} alt="FutureMe Logo" />
        </div>
        <div className="footer-links">
          <div className="footer-section">
            <h3>{t("footer.customerService")}</h3>
            <ul>
              <li>
                <a href="#">{t("footer.services")}</a>
              </li>
              <li>
                <a href="#">{t("footer.faq")}</a>
              </li>
              <li>
                <a href="#">{t("footer.privacy")}</a>
              </li>
              <li>
                <a href="#">{t("footer.termOfService")}</a>
              </li>
            </ul>
          </div>
          <div className="footer-section">
            <h3>{t("footer.followUs")}</h3>
            <div className="social-links">
              <a href="#" aria-label="Facebook">
                <FontAwesomeIcon icon={faFacebook} />
              </a>
              <a href="#" aria-label="X">
                <FontAwesomeIcon icon={faXTwitter} />
              </a>
              <a href="#" aria-label="Reddit">
                <FontAwesomeIcon icon={faReddit} />
              </a>
              <a href="#" aria-label="LinkedIn">
                <FontAwesomeIcon icon={faLinkedin} />
              </a>
            </div>
          </div>
          <div className="footer-section">
            <h3>{t("footer.contact")}</h3>
            <ul>
              <li>
                <a href="#">{t("footer.addressDetail")}</a>
              </li>
              <li>
                <a href="#">{t("footer.email")}</a>
              </li>
              <li>
                <a href="#">{t("footer.tel")}</a>
              </li>
            </ul>
          </div>
        </div>
      </div>
      <div className="footer-bottom">
        <p>&copy; 2024 FPTU Smart Lab. All rights reserved.</p>
      </div>
    </footer>
  )
}

export default Footer

