import React from 'react';
import { Typography, Row, Col, Card } from 'antd';
import bannerImage from './images/banner.png';
import teamMember1 from './images/teamMember1.png';
import teamMember2 from './images/teamMember2.png';
import teamMember3 from './images/teamMember3.png';

const { Title, Paragraph } = Typography;
const { Meta } = Card;

const AboutPage = () => {
  return (
    <div>
      <img src={bannerImage} alt="Banner" style={{ width: '100%', maxHeight: 400, objectFit: 'cover' }} />
      <div style={{ maxWidth: 800, margin: '0 auto', paddingTop: 50 }}>
        <Typography>
          <Title>À propos de TchateMe</Title>
          <Paragraph>
            TchateMe est une application de messagerie en ligne qui vise à connecter les gens du monde entier. Notre mission est de fournir une plateforme sécurisée et conviviale pour que les utilisateurs puissent partager des idées, des informations et des expériences sans crainte.
          </Paragraph>
          <Paragraph>
            Fondée en 2023, TchateMe est une entreprise en pleine croissance avec des millions d'utilisateurs actifs à travers le monde. Nous sommes fiers de notre communauté et de notre engagement envers la confidentialité et la sécurité de nos utilisateurs.
          </Paragraph>
          <Title level={2}>Notre équipe</Title>
          <Paragraph>
            Notre équipe est composée de professionnels talentueux et passionnés qui travaillent sans relâche pour créer la meilleure expérience possible pour nos utilisateurs. Nous sommes déterminés à continuer à innover et à améliorer notre produit pour répondre aux besoins changeants de notre communauté mondiale.
          </Paragraph>
        </Typography>
      </div>
      <Row gutter={[16, 16]} style={{ paddingTop: 50, paddingBottom: 50 }}>
        <Col xs={24} sm={12} md={8}>
          <Card
            hoverable
            style={{ width: '100%', textAlign: 'center' }}
            cover={<img alt="Team Member 1" src={teamMember1} />}
          >
            <Meta title="Helena Mabiala" description="Développeuse informatique" />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8}>
          <Card
            hoverable
            style={{ width: '100%', textAlign: 'center' }}
            cover={<img alt="Team Member 2" src={teamMember2} />}
          >
            <Meta title="Claude Tchango" description="Développeuse informatique" />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={8}>
          <Card
            hoverable
            style={{ width: '100%', textAlign: 'center' }}
            cover={<img alt="Team Member 3" src={teamMember3} />}
          >
            <Meta title="Nathan Trenet" description="Développeur informatique" />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default AboutPage;
