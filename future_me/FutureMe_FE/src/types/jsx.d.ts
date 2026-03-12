import { MathMLElement } from 'react';

declare module 'react' {
    interface HTMLAttributes<T> extends React.HTMLAttributes<T> { }
}

interface MathFieldElement extends MathMLElement { }

declare global {
    interface JSXIntrinsicElements {
        'math-field': React.DetailedHTMLProps<
            React.HTMLAttributes<MathFieldElement>,
            MathFieldElement
        >;
    }
}