import { Col, Row } from "react-bootstrap";
import CustomButton from "../../../components/common/button/custom-button/Custom-Button";
import "../QuestionBank/question-bank.css";
import { useTranslation } from "react-i18next";
import { useEffect, useState } from "react";

// Define interfaces based on the JSON structure
interface Domain {
  skill: string[];
}

interface Module {
  name: string;
  domain: Domain[];
}

interface LocaleData {
  questionSpecific: {
    module: Module[];
  };
}

function QuestionBank() {
  const { t, i18n } = useTranslation();
  const titleParts = t("questionBank.title", { returnObjects: true }) as Array<{
    className: string;
    text: string;
  }>;

  const [skills, setSkills] = useState<string[]>([]);

  useEffect(() => {
    const fetchSkills = async () => {
      try {
        const language = i18n.language || "en";
        // Import the JSON file and cast it to LocaleData
        const data = (await import(`../../../../i18n/locales/${language}.json`)) as LocaleData;
        const fetchedSkills = data.questionSpecific.module.flatMap(
          (module: Module) => module.domain.flatMap((domain: Domain) => domain.skill)
        );
        setSkills(fetchedSkills);
      } catch (error) {
        console.error("Error loading JSON file: ", error);
      }
    };

    fetchSkills();
  }, [i18n.language]);

  return (
    <div className="question-bank-container">
      <h1>
        {titleParts.map((part, index) => (
          <span key={index} className={part.className}>
            {part.text}
          </span>
        ))}
      </h1>
      <h6 style={{ fontWeight: "lighter", marginBottom: 24 }}>
        Write anything here if you want
      </h6>
      <div className="module-title">
        <h2>{t("questionSpecific.module.0.name")}</h2>
        <CustomButton
          width="400px"
          height="31px"
          border="1px solid #1A61CF;"
          title={t("questionBank.button.title.purchase")}
          color="black"
          backgroundColor="transparent"
          icon="../src//assets/images/all-icon/lock.svg"
        />
      </div>
      <Row className="skill-container">
        {skills.map((skill, index) => (
          <Col key={index} className="skill-item">
            {skill}
          </Col>
        ))}
      </Row>
    </div>
  );
}

export default QuestionBank;
