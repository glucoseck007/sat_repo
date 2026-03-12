import React, { useState, useEffect, useCallback } from "react";
import "./carousel.scss";
import { useTranslation } from "react-i18next";
import CustomButton from "../button/custom-button/Custom-Button";
import "./carousel.scss";

const Carousel: React.FC = () => {
  const { t } = useTranslation();
  const carouselItems = (t("homePage.carousel", { returnObjects: true }) as unknown) as { title: string; description: string }[] || [];

  const [currentSlide, setCurrentSlide] = useState(0);

  const nextSlide = useCallback(() => {
    setCurrentSlide((prevSlide) => (prevSlide + 1) % carouselItems.length);
  }, [carouselItems.length]);

  useEffect(() => {
    const intervalId = setInterval(nextSlide, 5000); // Change slide every 5 seconds
    return () => clearInterval(intervalId);
  }, [nextSlide]);

  if (carouselItems.length === 0) return null; // Tránh lỗi nếu dữ liệu chưa tải xong

  return (
    <div className="carousel">
      {carouselItems.map((item, index) => (
        <div key={index} className={`carousel-slide ${index === currentSlide ? "active" : ""}`}>
          <img
            src={`${import.meta.env.VITE_ASSETS_URL}/assets/images/homepage/bg-${index + 1}.jpg`} // Đường dẫn ảnh
            alt={item.title}
            style={{ height: "90vh", width: "100%", opacity: "30%" }}
          />
          <div className="carousel-content">
            <h2>{item.title}</h2>
            <p>{item.description}</p>
            <CustomButton className="button-experience" width="216px" borderRadius="5px" title={t("homePage.experience")}/>
          </div>
        </div>
      ))}

      {/* Indicators */}
      <div className="carousel-indicators">
        {carouselItems.map((_, index) => (
          <span
            key={index}
            className={`indicator ${index === currentSlide ? "active" : ""}`}
            onClick={() => setCurrentSlide(index)}
            aria-label={`Go to slide ${index + 1}`}
          />
        ))}
      </div>

      {/* Navigation buttons */}
    </div>
  );
};

export default Carousel;
