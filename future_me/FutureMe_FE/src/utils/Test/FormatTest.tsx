// utils/FormatText.tsx
import React from "react";

/**
 * Chuyển đổi chuỗi chứa \n thành các phần tử JSX với thẻ <br />
 * @param text Chuỗi đầu vào cần format
 * @returns JSX.Element
 */
export const formatText = (text: string | undefined | null): JSX.Element => {
  // Nếu text là undefined hoặc null, trả về chuỗi rỗng
  if (!text) {
    return <></>;
  }

  // Tách chuỗi thành mảng dựa trên \n
  const lines = text.split("\n");

  // Chuyển đổi mảng thành các phần tử JSX
  return (
    <>
      {lines.map((line, index) => (
        <React.Fragment key={index}>
          {line}
          {index < lines.length - 1 && <br />}
          {/* Thêm <br /> sau mỗi dòng trừ dòng cuối */}
        </React.Fragment>
      ))}
    </>
  );
};
