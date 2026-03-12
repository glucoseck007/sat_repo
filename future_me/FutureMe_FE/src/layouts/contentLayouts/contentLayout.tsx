import { Outlet } from 'react-router-dom';
import '../defaultLayout.scss';

const ContentLayout: React.FC = () => {
    return (
        <div className="main-layout">
            <div className="main-layout__content">
                <Outlet />
            </div>
        </div>
    );
};

export default ContentLayout;