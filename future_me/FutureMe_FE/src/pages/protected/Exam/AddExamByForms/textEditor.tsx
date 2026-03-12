import React, { useState, useEffect } from 'react';
import { Row, Col, Form } from 'react-bootstrap';
import ReactQuill, { Quill } from 'react-quill';
import 'react-quill/dist/quill.snow.css';
import 'katex/dist/katex.min.css';
import katex from 'katex';
import 'mathlive';
// Extend JSX for math-field
// declare global {
//     namespace JSX {
//         interface IntrinsicElements {
//             'math-field': React.DetailedHTMLProps<
//                 React.HTMLAttributes<MathfieldElement>,
//                 MathfieldElement
//             >;
//         }
//     }
// }

// Create a custom Quill blot for LaTeX formulas using KaTeX
const BlockEmbed = Quill.import('blots/block/embed');
class FormulaBlot extends BlockEmbed {
    static create(value: string) {
        let node = super.create();
        katex.render(value, node, { throwOnError: false });
        node.setAttribute('data-value', value);
        return node;
    }
    static value(node: HTMLElement) {
        return node.getAttribute('data-value');
    }
}
FormulaBlot.blotName = 'formula';
FormulaBlot.tagName = 'div';
FormulaBlot.className = 'ql-formula';
Quill.register(FormulaBlot);



// const localMathFieldRef = useRef<MathfieldElement | null>(null);
// const [mathFieldValue, setMathFieldValue] = useState<string>('');

// Configure ReactQuill modules with a custom toolbar that includes a formula button.
const modules = {
    toolbar: {
        container: [
            [{ header: [1, 2, 3, false] }],
            ['bold', 'italic', 'underline', 'strike'],
            ['blockquote', 'code-block'],
            [{ script: 'sub' }, { script: 'super' }],
            [{ list: 'ordered' }, { list: 'bullet' }, { indent: '-1' }, { indent: '+1' }],
            [{ align: [] }],
            [{ color: [] }],
            ['link', 'image'],
            ['formula'], // Custom button for formulas
            ['clean'],
        ],
        handlers: {
            // formula: function () {
            //     // 'this' is bound to the Quill instance
            //     insertFormula(this);
            // },
        },
    },
};

const ExplanationEditor: React.FC = () => {
    const [explanation, setExplanation] = useState<string>('');

    const handleChange = (content: string) => {
        setExplanation(content);
    };

    useEffect(() => {
        console.log('Explanation:', explanation);
    }, [explanation]);

    return (
        <Row className="mt-3">
            <Col>
                <Form.Label>Explanation</Form.Label>
                <ReactQuill
                    value={explanation}
                    onChange={handleChange}
                    modules={modules}
                />
            </Col>
        </Row>
    );
};

export default ExplanationEditor;
