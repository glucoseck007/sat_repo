import Carousel from "../../components/common/carousel/Carousel";
import HeroSection from "../../components/layout/section/heroSection/HeroSection";
import WhyChooseUs from "../../components/layout/section/whyChooseUs/WhyChooseUs";
import vi from "../../../i18n/locales/vi.json";

function Home() {
  return (
    <main>
      <Carousel />
      <HeroSection />
      <WhyChooseUs {...vi.homePage.whyChooseUs} />
      {/* <ExpertsSection /> */}
    </main>
  );
}

export default Home;
